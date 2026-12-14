package com.lvbosen.thermal.module.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvbosen.thermal.module.system.dto.SendLogDraft;
import com.lvbosen.thermal.module.system.entity.MsgSendLog;
import com.lvbosen.thermal.module.system.mapper.MsgSendLogMapper;
import com.lvbosen.thermal.module.system.service.MessageSendLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息发送日志写入。
 *
 * <p>与操作日志一致，日志写入失败只记录错误日志，不阻断业务返回；字段按表结构截断，
 * 避免超长邮箱列表或异常堆栈导致插入失败。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageSendLogServiceImpl implements MessageSendLogService {

    private static final String CHANNEL_EMAIL = "EMAIL";

    private static final String STATUS_SUCCESS = "SUCCESS";

    private static final String STATUS_FAIL = "FAIL";

    private static final int NAME_MAX_LENGTH = 100;

    private static final int DETAIL_MAX_LENGTH = 500;

    private static final int FAIL_REASON_MAX_LENGTH = 500;

    private final MsgSendLogMapper msgSendLogMapper;

    @Override
    public void record(String scene, List<String> receivers, List<String> invalidReceivers,
                       boolean success, String failReason) {
        record(new SendLogDraft(null, scene, receivers, invalidReceivers, success, 0, null, failReason));
    }

    @Override
    public void record(SendLogDraft draft) {
        try {
            MsgSendLog sendLog = new MsgSendLog();
            sendLog.setSubscriptionId(draft.subscriptionId());
            sendLog.setSubscriptionName(truncate(draft.scene(), NAME_MAX_LENGTH));
            sendLog.setChannel(CHANNEL_EMAIL);
            sendLog.setSendTime(LocalDateTime.now());
            sendLog.setStatus(draft.success() ? STATUS_SUCCESS : STATUS_FAIL);
            sendLog.setReceiverCount(draft.receivers().size());
            sendLog.setDetail(truncate(describeReceivers(draft.receivers(), draft.invalidReceivers(),
                    draft.detailSuffix()), DETAIL_MAX_LENGTH));
            sendLog.setRetryCount(Math.max(draft.retryCount(), 0));
            sendLog.setFailReason(draft.success() ? null : truncate(draft.failReason(), FAIL_REASON_MAX_LENGTH));
            msgSendLogMapper.insert(sendLog);
        } catch (Exception ex) {
            log.error("消息发送日志写入失败：scene={}, success={}", draft.scene(), draft.success(), ex);
        }
    }

    @Override
    public IPage<MsgSendLog> pageLogs(String status, long pageNum, long pageSize) {
        return msgSendLogMapper.selectPage(new Page<>(pageNum, pageSize),
                Wrappers.<MsgSendLog>lambdaQuery()
                        .eq(status != null && !status.isBlank(), MsgSendLog::getStatus, status)
                        .orderByDesc(MsgSendLog::getSendTime)
                        .orderByDesc(MsgSendLog::getId));
    }

    @Override
    public List<MsgSendLog> recentSubscriptionFailures(LocalDateTime since, int limit) {
        return msgSendLogMapper.selectPage(new Page<>(1, limit),
                        Wrappers.<MsgSendLog>lambdaQuery()
                                .eq(MsgSendLog::getStatus, STATUS_FAIL)
                                .isNotNull(MsgSendLog::getSubscriptionId)
                                .ge(MsgSendLog::getSendTime, since)
                                .orderByDesc(MsgSendLog::getSendTime)
                                .orderByDesc(MsgSendLog::getId))
                .getRecords();
    }

    private static String describeReceivers(List<String> receivers, List<String> invalidReceivers,
                                            String detailSuffix) {
        StringBuilder detail = new StringBuilder("收件人：")
                .append(receivers.isEmpty() ? "无" : String.join("，", receivers));
        if (!invalidReceivers.isEmpty()) {
            detail.append("；已跳过格式不合法的地址：")
                    .append(String.join("，", invalidReceivers));
        }
        if (detailSuffix != null && !detailSuffix.isBlank()) {
            detail.append("；").append(detailSuffix);
        }
        return detail.toString();
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
