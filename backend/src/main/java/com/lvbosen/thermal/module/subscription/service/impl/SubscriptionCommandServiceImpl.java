package com.lvbosen.thermal.module.subscription.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.mail.EmailAddresses;
import com.lvbosen.thermal.module.subscription.dto.SubscriptionSaveRequest;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscriptionReceiver;
import com.lvbosen.thermal.module.subscription.enums.SendTrigger;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionFormat;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionPeriod;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionTemplate;
import com.lvbosen.thermal.module.subscription.mapper.MsgSubscriptionMapper;
import com.lvbosen.thermal.module.subscription.mapper.MsgSubscriptionReceiverMapper;
import com.lvbosen.thermal.module.subscription.service.SubscriptionCommandService;
import com.lvbosen.thermal.module.subscription.service.SubscriptionSendService;
import com.lvbosen.thermal.module.subscription.support.SubscriptionConstants;
import com.lvbosen.thermal.module.subscription.support.SubscriptionConverter;
import com.lvbosen.thermal.module.subscription.vo.SendResultVO;
import com.lvbosen.thermal.module.subscription.vo.SubscriptionVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 报表订阅写操作实现。
 *
 * <p>周期、模板、格式与接收人在服务层统一校验：非自定义周期必须有 HH:mm 发送时刻，
 * 自定义周期必须有合法的六段 cron 表达式，接收人至少一人且格式合法。保存时整份替换
 * 接收人行（旧行逻辑删除），因此列表回显与提交内容一致。</p>
 */
@Service
@RequiredArgsConstructor
public class SubscriptionCommandServiceImpl implements SubscriptionCommandService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final MsgSubscriptionMapper subscriptionMapper;

    private final MsgSubscriptionReceiverMapper receiverMapper;

    private final SubscriptionSendService subscriptionSendService;

    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SubscriptionVO create(SubscriptionSaveRequest request) {
        Validated validated = validate(request);
        MsgSubscription entity = new MsgSubscription();
        apply(entity, request, validated, request.getEnabled() == null || request.getEnabled());
        subscriptionMapper.insert(entity);
        replaceReceivers(entity.getId(), validated.receivers());
        operationLogService.recordSuccess(SubscriptionConstants.LOG_MODULE,
                SubscriptionConstants.ACTION_CREATE, describe(entity, validated.receivers()));
        return SubscriptionConverter.toVO(entity, validated.receivers());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SubscriptionVO update(Long id, SubscriptionSaveRequest request) {
        MsgSubscription entity = requireSubscription(id);
        Validated validated = validate(request);
        boolean enabled = request.getEnabled() == null
                ? Boolean.TRUE.equals(entity.getEnabled())
                : request.getEnabled();
        apply(entity, request, validated, enabled);
        subscriptionMapper.updateById(entity);
        replaceReceivers(id, validated.receivers());
        operationLogService.recordSuccess(SubscriptionConstants.LOG_MODULE,
                SubscriptionConstants.ACTION_UPDATE, describe(entity, validated.receivers()));
        return SubscriptionConverter.toVO(entity, validated.receivers());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MsgSubscription entity = requireSubscription(id);
        subscriptionMapper.deleteById(id);
        receiverMapper.delete(Wrappers.<MsgSubscriptionReceiver>lambdaQuery()
                .eq(MsgSubscriptionReceiver::getSubscriptionId, id));
        operationLogService.recordSuccess(SubscriptionConstants.LOG_MODULE,
                SubscriptionConstants.ACTION_DELETE, "订阅=" + entity.getSubscriptionName());
    }

    @Override
    public SubscriptionVO toggle(Long id, boolean enabled) {
        MsgSubscription entity = requireSubscription(id);
        MsgSubscription update = new MsgSubscription();
        update.setId(id);
        update.setEnabled(enabled);
        subscriptionMapper.updateById(update);
        entity.setEnabled(enabled);
        operationLogService.recordSuccess(SubscriptionConstants.LOG_MODULE,
                SubscriptionConstants.ACTION_TOGGLE,
                "订阅=" + entity.getSubscriptionName() + ", 状态=" + (enabled ? "启用" : "停用"));
        return SubscriptionConverter.toVO(entity, loadReceivers(id));
    }

    @Override
    public SendResultVO sendNow(Long id) {
        requireSubscription(id);
        return subscriptionSendService.send(id, SendTrigger.MANUAL);
    }

    private MsgSubscription requireSubscription(Long id) {
        MsgSubscription entity = subscriptionMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订阅不存在或已删除");
        }
        return entity;
    }

    private void apply(MsgSubscription entity, SubscriptionSaveRequest request, Validated validated,
                       boolean enabled) {
        entity.setSubscriptionName(request.getSubscriptionName().trim());
        entity.setTemplateCode(validated.template().name());
        entity.setPeriodType(validated.period().name());
        entity.setCronExpr(validated.cronExpr() == null ? "" : validated.cronExpr());
        entity.setSendTime(validated.sendTime());
        entity.setFormat(validated.format().name());
        entity.setEnabled(enabled);
        // updateById 默认跳过 null 字段，备注与 cron 用空串表达“已清空”，否则刷新后会回显旧值
        entity.setRemark(request.getRemark() == null || request.getRemark().isBlank()
                ? ""
                : request.getRemark().trim());
    }

    private void replaceReceivers(Long subscriptionId, List<String> receivers) {
        receiverMapper.delete(Wrappers.<MsgSubscriptionReceiver>lambdaQuery()
                .eq(MsgSubscriptionReceiver::getSubscriptionId, subscriptionId));
        for (int i = 0; i < receivers.size(); i++) {
            MsgSubscriptionReceiver receiver = new MsgSubscriptionReceiver();
            receiver.setSubscriptionId(subscriptionId);
            receiver.setReceiverEmail(receivers.get(i));
            receiver.setSortNo(i + 1);
            receiverMapper.insert(receiver);
        }
    }

    private List<String> loadReceivers(Long subscriptionId) {
        return receiverMapper.selectBySubscriptionId(subscriptionId).stream()
                .map(MsgSubscriptionReceiver::getReceiverEmail)
                .toList();
    }

    /**
     * 校验并归一化请求：枚举编码、发送时刻、cron 与接收人。
     */
    private Validated validate(SubscriptionSaveRequest request) {
        SubscriptionTemplate template = SubscriptionTemplate.fromCode(request.getTemplateCode());
        SubscriptionPeriod period = SubscriptionPeriod.fromCode(request.getPeriodType());
        SubscriptionFormat format = SubscriptionFormat.fromCode(request.getFormat());

        List<String> receivers = EmailAddresses.normalize(request.getReceivers());
        if (receivers.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请至少配置一个接收人邮箱");
        }
        List<String> invalid = receivers.stream().filter(address -> !EmailAddresses.isValid(address)).toList();
        if (!invalid.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "接收人邮箱格式不合法：" + String.join("，", invalid));
        }

        LocalTime sendTime = null;
        String cronExpr = null;
        if (period == SubscriptionPeriod.CRON) {
            if (request.getCronExpr() == null || request.getCronExpr().isBlank()) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "自定义周期需填写 cron 表达式");
            }
            cronExpr = request.getCronExpr().trim();
            try {
                CronExpression.parse(cronExpr);
            } catch (IllegalArgumentException ex) {
                throw new BusinessException(ErrorCode.PARAM_INVALID,
                        "cron 表达式不合法，示例：0 30 8 * * MON");
            }
        } else {
            if (request.getSendTime() == null || request.getSendTime().isBlank()) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择发送时间");
            }
            sendTime = LocalTime.parse(request.getSendTime().trim(), TIME_FORMAT);
        }
        return new Validated(template, period, format, sendTime, cronExpr, receivers);
    }

    private String describe(MsgSubscription entity, List<String> receivers) {
        return "订阅=" + entity.getSubscriptionName()
                + ", 模板=" + entity.getTemplateCode()
                + ", 周期=" + SubscriptionPeriod.fromCode(entity.getPeriodType())
                .describe(entity.getSendTime(), entity.getCronExpr())
                + ", 接收人=" + receivers.size() + " 人"
                + ", 状态=" + (Boolean.TRUE.equals(entity.getEnabled()) ? "启用" : "停用");
    }

    /**
     * 校验后的请求快照。
     */
    private record Validated(SubscriptionTemplate template, SubscriptionPeriod period,
                             SubscriptionFormat format, LocalTime sendTime, String cronExpr,
                             List<String> receivers) {
    }
}
