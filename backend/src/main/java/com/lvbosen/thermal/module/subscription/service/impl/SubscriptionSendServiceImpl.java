package com.lvbosen.thermal.module.subscription.service.impl;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.mail.EmailAddresses;
import com.lvbosen.thermal.common.mail.MailDeliveryResult;
import com.lvbosen.thermal.common.mail.MailDeliveryService;
import com.lvbosen.thermal.common.mail.MailMessage;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.enums.SendTrigger;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionFormat;
import com.lvbosen.thermal.module.subscription.mapper.MsgSubscriptionMapper;
import com.lvbosen.thermal.module.subscription.mapper.MsgSubscriptionReceiverMapper;
import com.lvbosen.thermal.module.subscription.service.SubscriptionReportService;
import com.lvbosen.thermal.module.subscription.service.SubscriptionSendService;
import com.lvbosen.thermal.module.subscription.support.ReportDocument;
import com.lvbosen.thermal.module.subscription.support.ReportExcelWriter;
import com.lvbosen.thermal.module.subscription.support.SubscriptionConstants;
import com.lvbosen.thermal.module.subscription.support.SubscriptionReportHtmlBuilder;
import com.lvbosen.thermal.module.subscription.support.SubscriptionSettings;
import com.lvbosen.thermal.module.subscription.vo.SendResultVO;
import com.lvbosen.thermal.module.system.dto.SendLogDraft;
import com.lvbosen.thermal.module.system.service.MessageSendLogService;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订阅发送实现。
 *
 * <p>一次发送动作只写一条发送日志：成功时记录实际重试次数，失败时记录最后一次失败原因；
 * SMTP 投递失败按 {@code report.retry.times} 重试，间隔取
 * {@code report.retry.interval.seconds}。报表生成失败与未配置收件人不投入重试，直接记失败。
 * 发送最终失败时除发送失败审计外，另写一条“订阅发送失败提醒”审计，订阅页顶部提示条
 * 读取发送日志中的失败记录。</p>
 *
 * <p>投递异常不向上抛出：报表生成或 SMTP 失败都收敛为失败结果，便于页面展示失败原因；
 * 无论成功失败都回写 {@code last_send_time} 与 {@code last_send_status}。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionSendServiceImpl implements SubscriptionSendService {

    private final MsgSubscriptionMapper subscriptionMapper;

    private final MsgSubscriptionReceiverMapper receiverMapper;

    private final SubscriptionReportService subscriptionReportService;

    private final MailDeliveryService mailDeliveryService;

    private final MessageSendLogService messageSendLogService;

    private final OperationLogService operationLogService;

    private final SubscriptionSettings subscriptionSettings;

    @Override
    public SendResultVO send(Long subscriptionId, SendTrigger trigger) {
        MsgSubscription subscription = subscriptionMapper.selectById(subscriptionId);
        if (subscription == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订阅不存在或已删除");
        }

        List<String> configured = receiverMapper.selectBySubscriptionId(subscriptionId).stream()
                .map(receiver -> receiver.getReceiverEmail())
                .toList();
        EmailAddresses.Partition partition = EmailAddresses.partition(configured);
        List<String> receivers = partition.valid();
        List<String> invalidReceivers = partition.invalid();

        SendResultVO result = new SendResultVO();
        result.setSubscriptionId(subscriptionId);
        result.setSubscriptionName(subscription.getSubscriptionName());
        result.setReceivers(receivers);
        result.setReceiverCount(receivers.size());
        result.setSendTime(LocalDateTime.now());

        if (receivers.isEmpty()) {
            String reason = configured.isEmpty() ? "订阅未配置接收人" : "订阅接收人邮箱格式均不合法";
            return complete(subscription, result, trigger, invalidReceivers, 0, false, reason, "未调用 SMTP");
        }

        ReportDocument document;
        MailMessage.Attachment attachment = null;
        try {
            document = subscriptionReportService.build(subscription);
            if (isExcel(subscription)) {
                attachment = new MailMessage.Attachment(ReportExcelWriter.fileName(document),
                        ReportExcelWriter.CONTENT_TYPE, ReportExcelWriter.toBytes(document));
            }
        } catch (RuntimeException ex) {
            log.warn("订阅报表生成失败：id={}, name={}", subscriptionId,
                    subscription.getSubscriptionName(), ex);
            String reason = ex instanceof BusinessException
                    ? "报表生成失败：" + ex.getMessage()
                    : "报表生成失败：" + ex.getClass().getSimpleName();
            return complete(subscription, result, trigger, invalidReceivers, 0, false, reason, "未调用 SMTP");
        }

        String html = SubscriptionReportHtmlBuilder.build(document, subscription.getSubscriptionName());
        String subject = "【" + document.title() + "】" + subscription.getSubscriptionName()
                + "（" + document.periodLabel() + "）";
        MailMessage message = new MailMessage(receivers, subject, html, attachment);

        int maxRetry = subscriptionSettings.retryTimes();
        long retryInterval = subscriptionSettings.retryIntervalMillis();
        int retryCount = 0;
        MailDeliveryResult delivery = null;
        for (int attempt = 0; attempt <= maxRetry; attempt++) {
            if (attempt > 0) {
                if (!pause(retryInterval)) {
                    break;
                }
                retryCount = attempt;
            }
            delivery = mailDeliveryService.deliver(message);
            if (delivery.success()) {
                break;
            }
        }

        boolean success = delivery != null && delivery.success();
        String failReason = success ? null : (delivery == null ? "投递未执行" : delivery.failReason());
        result.setSendTime(LocalDateTime.now());
        String detailSuffix = success
                ? successDetail(receivers.size(), retryCount, attachment == null)
                : failureDetail(retryCount);
        return complete(subscription, result, trigger, invalidReceivers, retryCount, success,
                failReason, detailSuffix);
    }

    /**
     * 统一收口：写发送日志、回写最近发送状态、写操作审计并返回结果。
     */
    private SendResultVO complete(MsgSubscription subscription, SendResultVO result, SendTrigger trigger,
                                  List<String> invalidReceivers, int retryCount, boolean success,
                                  String failReason, String detailSuffix) {
        LocalDateTime sendTime = result.getSendTime();
        messageSendLogService.record(new SendLogDraft(subscription.getId(),
                subscription.getSubscriptionName(), result.getReceivers(), invalidReceivers,
                success, retryCount, detailSuffix, failReason));

        MsgSubscription update = new MsgSubscription();
        update.setId(subscription.getId());
        update.setLastSendTime(sendTime);
        update.setLastSendStatus(success
                ? SubscriptionConstants.STATUS_SUCCESS
                : SubscriptionConstants.STATUS_FAIL);
        subscriptionMapper.updateById(update);

        String detail = "订阅=" + subscription.getSubscriptionName()
                + ", 触发=" + trigger.getLabel()
                + ", 收件人=" + (result.getReceivers().isEmpty()
                ? "无" : String.join("，", result.getReceivers()))
                + ", 重试=" + retryCount;
        if (success) {
            operationLogService.recordSuccess(SubscriptionConstants.LOG_MODULE,
                    SubscriptionConstants.ACTION_SEND, detail);
        } else {
            operationLogService.recordFailure(SubscriptionConstants.LOG_MODULE,
                    SubscriptionConstants.ACTION_SEND, detail, failReason);
            operationLogService.recordFailure(SubscriptionConstants.LOG_MODULE,
                    SubscriptionConstants.ACTION_REMINDER,
                    "订阅=" + subscription.getSubscriptionName() + "，" + failureDetail(retryCount)
                            + "，已生成站内提醒", failReason);
            log.warn("订阅发送失败，已生成站内提醒：id={}, name={}, retry={}",
                    subscription.getId(), subscription.getSubscriptionName(), retryCount);
        }

        result.setRetryCount(retryCount);
        result.setSuccess(success);
        result.setFailReason(success ? null : failReason);
        return result;
    }

    private boolean isExcel(MsgSubscription subscription) {
        return SubscriptionFormat.EXCEL.name().equalsIgnoreCase(subscription.getFormat());
    }

    private String successDetail(int receiverCount, int retryCount, boolean htmlOnly) {
        StringBuilder detail = new StringBuilder("已推送至 ").append(receiverCount).append(" 位接收人");
        if (retryCount > 0) {
            detail.append("，重试 ").append(retryCount).append(" 次后成功");
        }
        if (htmlOnly) {
            detail.append("；PDF 格式以 HTML 正文投递");
        }
        return detail.toString();
    }

    private String failureDetail(int retryCount) {
        return retryCount > 0 ? "重试 " + retryCount + " 次仍失败" : "发送失败";
    }

    private boolean pause(long millis) {
        if (millis <= 0) {
            return true;
        }
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("订阅发送重试等待被中断，停止重试");
            return false;
        }
    }
}
