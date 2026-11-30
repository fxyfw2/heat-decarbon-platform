package com.lvbosen.thermal.common.mail;

import java.util.List;

/**
 * 一封待投递的 HTML 邮件。
 *
 * @param recipients 收件人地址，调用方需先完成格式过滤
 * @param subject    邮件主题
 * @param html       邮件正文（HTML）
 */
public record MailMessage(List<String> recipients, String subject, String html) {

    public MailMessage {
        recipients = List.copyOf(recipients);
    }
}
