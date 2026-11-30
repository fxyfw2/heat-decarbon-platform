package com.lvbosen.thermal.module.system.service.impl;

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
        try {
            MsgSendLog sendLog = new MsgSendLog();
            sendLog.setSubscriptionName(truncate(scene, NAME_MAX_LENGTH));
            sendLog.setChannel(CHANNEL_EMAIL);
            sendLog.setSendTime(LocalDateTime.now());
            sendLog.setStatus(success ? STATUS_SUCCESS : STATUS_FAIL);
            sendLog.setReceiverCount(receivers.size());
            sendLog.setDetail(truncate(describeReceivers(receivers, invalidReceivers), DETAIL_MAX_LENGTH));
            sendLog.setRetryCount(0);
            sendLog.setFailReason(success ? null : truncate(failReason, FAIL_REASON_MAX_LENGTH));
            msgSendLogMapper.insert(sendLog);
        } catch (Exception ex) {
            log.error("消息发送日志写入失败：scene={}, success={}", scene, success, ex);
        }
    }

    private static String describeReceivers(List<String> receivers, List<String> invalidReceivers) {
        StringBuilder detail = new StringBuilder("收件人：")
                .append(receivers.isEmpty() ? "无" : String.join("，", receivers));
        if (!invalidReceivers.isEmpty()) {
            detail.append("；已跳过格式不合法的地址：")
                    .append(String.join("，", invalidReceivers));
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
