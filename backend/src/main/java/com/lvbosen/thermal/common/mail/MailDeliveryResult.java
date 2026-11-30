package com.lvbosen.thermal.common.mail;

/**
 * 邮件投递结果；失败不抛异常，由调用方落发送日志并向页面返回原因。
 *
 * @param success       是否投递成功
 * @param receiverCount 收件人数
 * @param failReason    失败原因，成功时为 null
 */
public record MailDeliveryResult(boolean success, int receiverCount, String failReason) {

    public static MailDeliveryResult success(int receiverCount) {
        return new MailDeliveryResult(true, receiverCount, null);
    }

    public static MailDeliveryResult failure(int receiverCount, String failReason) {
        return new MailDeliveryResult(false, receiverCount, failReason);
    }
}
