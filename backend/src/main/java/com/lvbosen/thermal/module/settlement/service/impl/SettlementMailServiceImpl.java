package com.lvbosen.thermal.module.settlement.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.mail.MailDeliveryResult;
import com.lvbosen.thermal.common.mail.MailDeliveryService;
import com.lvbosen.thermal.common.mail.MailMessage;
import com.lvbosen.thermal.module.settlement.entity.BizSettlement;
import com.lvbosen.thermal.module.settlement.enums.SettlementStatus;
import com.lvbosen.thermal.module.settlement.enums.SettlementType;
import com.lvbosen.thermal.module.settlement.mapper.BizSettlementMapper;
import com.lvbosen.thermal.module.settlement.service.SettlementMailService;
import com.lvbosen.thermal.module.settlement.support.SettlementConstants;
import com.lvbosen.thermal.module.settlement.support.SettlementMailContentBuilder;
import com.lvbosen.thermal.module.settlement.support.SettlementSnapshotCodec;
import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementSendResultVO;
import com.lvbosen.thermal.module.system.entity.SysParam;
import com.lvbosen.thermal.module.system.mapper.SysParamMapper;
import com.lvbosen.thermal.module.system.service.MessageSendLogService;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 结算单邮件发送实现。
 *
 * <p>收件人取 {@code sys_param} 的 {@code settlement.mail.receivers}，多个地址以逗号或分号分隔；
 * 格式不合法的地址跳过并在结果中列明。投递失败不抛异常：写 {@code msg_send_log} 与失败审计后
 * 返回失败结果，单据保持“已生成”，可直接重发。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementMailServiceImpl implements SettlementMailService {

    private static final String LOG_MODULE = "账单结算";

    private static final String ACTION_SEND = "结算单邮件发送";

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final String RECEIVER_SEPARATOR = "[,，;；\\s]+";

    private final BizSettlementMapper settlementMapper;

    private final SysParamMapper sysParamMapper;

    private final SettlementSnapshotCodec snapshotCodec;

    private final MailDeliveryService mailDeliveryService;

    private final MessageSendLogService messageSendLogService;

    private final OperationLogService operationLogService;

    @Override
    public SettlementSendResultVO sendEmail(Long id) {
        BizSettlement entity = settlementMapper.selectById(id);
        if (entity == null || !SettlementType.MONTH.name().equals(entity.getSettlementType())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "结算单不存在或已删除");
        }
        SettlementPreviewVO sheet = snapshotCodec.read(entity.getSnapshotJson());

        List<String> configured = loadConfiguredReceivers();
        List<String> receivers = new ArrayList<>();
        List<String> invalidReceivers = new ArrayList<>();
        for (String address : configured) {
            if (EMAIL_PATTERN.matcher(address).matches()) {
                receivers.add(address);
            } else {
                invalidReceivers.add(address);
            }
        }

        SettlementSendResultVO result = new SettlementSendResultVO();
        result.setSettlementId(entity.getId());
        result.setSettlementNo(entity.getSettlementNo());
        result.setReceivers(receivers);
        result.setInvalidReceivers(invalidReceivers);
        result.setReceiverCount(receivers.size());
        result.setSendTime(LocalDateTime.now());
        result.setEmailSentTime(entity.getEmailSentTime());

        if (receivers.isEmpty()) {
            String reason = configured.isEmpty()
                    ? "未配置结算单邮件收件人"
                    : "配置的收件人邮箱格式均不合法";
            messageSendLogService.record("结算单 " + entity.getSettlementNo(),
                    List.of(), configured, false, reason);
            operationLogService.recordFailure(LOG_MODULE, ACTION_SEND,
                    "单据=" + entity.getSettlementNo() + ", 收件人=" + String.join("，", configured),
                    reason);
            result.setFailReason(reason);
            return result;
        }

        String subject = "【结算单】" + sheet.getProjectName() + " "
                + entity.getPeriodMonth() + " 月度收益结算单";
        String html = SettlementMailContentBuilder.build(sheet);
        MailDeliveryResult delivery = mailDeliveryService.deliver(
                new MailMessage(receivers, subject, html));

        messageSendLogService.record("结算单 " + entity.getSettlementNo(),
                receivers, invalidReceivers, delivery.success(), delivery.failReason());

        if (delivery.success()) {
            LocalDateTime sentTime = LocalDateTime.now();
            updateSendState(entity.getId(), sentTime);
            result.setSuccess(true);
            result.setSendTime(sentTime);
            result.setEmailSentTime(sentTime);
            operationLogService.recordSuccess(LOG_MODULE, ACTION_SEND,
                    "单据=" + entity.getSettlementNo() + ", 收件人=" + String.join("，", receivers)
                            + ", 结果=成功");
            log.info("结算单邮件发送成功：id={}, no={}, receivers={}",
                    entity.getId(), entity.getSettlementNo(), receivers.size());
        } else {
            result.setSuccess(false);
            result.setFailReason(delivery.failReason());
            operationLogService.recordFailure(LOG_MODULE, ACTION_SEND,
                    "单据=" + entity.getSettlementNo() + ", 收件人=" + String.join("，", receivers),
                    delivery.failReason());
            log.warn("结算单邮件发送失败：id={}, no={}, reason={}",
                    entity.getId(), entity.getSettlementNo(), delivery.failReason());
        }
        return result;
    }

    /**
     * 只更新状态与邮件发送时间，显式绕开金额字段；更新字段自动填充更新人与更新时间。
     */
    private void updateSendState(Long id, LocalDateTime sentTime) {
        BizSettlement update = new BizSettlement();
        update.setId(id);
        update.setStatus(SettlementStatus.SENT.name());
        update.setEmailSentTime(sentTime);
        settlementMapper.updateById(update);
    }

    private List<String> loadConfiguredReceivers() {
        List<SysParam> params = sysParamMapper.selectList(Wrappers.<SysParam>lambdaQuery()
                .eq(SysParam::getParamKey, SettlementConstants.PARAM_MAIL_RECEIVERS));
        if (params.isEmpty() || params.get(0).getParamValue() == null) {
            return List.of();
        }
        String raw = params.get(0).getParamValue().trim();
        if (raw.isEmpty()) {
            return List.of();
        }
        return Arrays.stream(raw.split(RECEIVER_SEPARATOR))
                .map(String::trim)
                .filter(address -> !address.isEmpty())
                .distinct()
                .toList();
    }
}
