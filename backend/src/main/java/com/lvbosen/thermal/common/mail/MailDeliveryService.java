package com.lvbosen.thermal.common.mail;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * SMTP 邮件投递。
 *
 * <p>使用 {@code spring.mail.*} 配置；演示环境默认指向 {@code localhost:25}，没有 SMTP 服务时
 * 投递会失败，本类把异常收敛为 {@link MailDeliveryResult#failure}，由业务层写发送日志并返回
 * 失败原因，不抛 500。生产部署通过 {@code MAIL_HOST}、{@code MAIL_FROM} 等环境变量覆盖。</p>
 */
@Slf4j
@Service
public class MailDeliveryService {

    private static final int FAIL_REASON_MAX_LENGTH = 480;

    private final JavaMailSender mailSender;

    private final String from;

    public MailDeliveryService(JavaMailSender mailSender,
                               @Value("${thermal.mail.from:settlement@lvbosen.com}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    /**
     * 同步投递 HTML 邮件；返回结果而不是抛异常。带附件时构建 multipart 消息。
     */
    public MailDeliveryResult deliver(MailMessage message) {
        int receiverCount = message.recipients().size();
        if (receiverCount == 0) {
            return MailDeliveryResult.failure(0, "未配置有效的收件人");
        }
        MailMessage.Attachment attachment = message.attachment();
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    mimeMessage, attachment != null, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(message.recipients().toArray(String[]::new));
            helper.setSubject(message.subject());
            helper.setText(message.html(), true);
            if (attachment != null) {
                helper.addAttachment(attachment.fileName(),
                        new ByteArrayResource(attachment.content()), attachment.contentType());
            }
            mailSender.send(mimeMessage);
            log.info("邮件投递成功：subject={}, receivers={}", message.subject(), receiverCount);
            return MailDeliveryResult.success(receiverCount);
        } catch (Exception ex) {
            String reason = describe(ex);
            log.warn("邮件投递失败：subject={}, receivers={}, reason={}",
                    message.subject(), receiverCount, reason);
            return MailDeliveryResult.failure(receiverCount, reason);
        }
    }

    private String describe(Exception ex) {
        String message = ex.getMessage();
        String reason = message == null || message.isBlank()
                ? ex.getClass().getSimpleName()
                : ex.getClass().getSimpleName() + "：" + message;
        return reason.length() > FAIL_REASON_MAX_LENGTH
                ? reason.substring(0, FAIL_REASON_MAX_LENGTH)
                : reason;
    }
}
