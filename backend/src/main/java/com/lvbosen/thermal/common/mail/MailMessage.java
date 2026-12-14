package com.lvbosen.thermal.common.mail;

import java.util.List;

/**
 * 一封待投递的 HTML 邮件。
 *
 * @param recipients 收件人地址，调用方需先完成格式过滤
 * @param subject    邮件主题
 * @param html       邮件正文（HTML）
 * @param attachment 可选附件；为 {@code null} 时按纯 HTML 正文投递
 */
public record MailMessage(List<String> recipients, String subject, String html,
                          Attachment attachment) {

    public MailMessage {
        recipients = List.copyOf(recipients);
    }

    /**
     * 无附件的邮件，结算单正文走该构造器。
     */
    public MailMessage(List<String> recipients, String subject, String html) {
        this(recipients, subject, html, null);
    }

    /**
     * 邮件附件：报表订阅的 Excel 报表以字节数组随信发送，不落盘。
     *
     * @param fileName    附件文件名，需含扩展名
     * @param contentType MIME 类型
     * @param content     文件内容
     */
    public record Attachment(String fileName, String contentType, byte[] content) {

        public Attachment {
            content = content.clone();
        }

        @Override
        public byte[] content() {
            return content.clone();
        }
    }
}
