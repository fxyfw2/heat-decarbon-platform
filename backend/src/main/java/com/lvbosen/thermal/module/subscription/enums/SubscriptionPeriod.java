package com.lvbosen.thermal.module.subscription.enums;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 发送周期：与 {@code msg_subscription.period_type} 的取值一一对应。
 *
 * <p>每日、每周、每月只保存发送时刻 {@code send_time}，由系统推导具体时点：
 * 每日为当天、每周为周一、每月为 1 日。自定义周期使用 {@code cron_expr}，
 * 按 Spring CronExpression 的六段格式匹配分钟。</p>
 */
@Getter
@RequiredArgsConstructor
public enum SubscriptionPeriod {

    DAILY("每日"),
    WEEKLY("每周"),
    MONTHLY("每月"),
    CRON("自定义 Cron");

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final String label;

    public static SubscriptionPeriod fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择发送周期");
        }
        try {
            return SubscriptionPeriod.valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "发送周期仅支持 " + codes());
        }
    }

    public static String codes() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.joining(" / "));
    }

    /**
     * 列表展示文案，例如“每日 08:00”“每周一 08:00”“Cron 0 30 8 * * MON”。
     */
    public String describe(LocalTime sendTime, String cronExpr) {
        return switch (this) {
            case DAILY -> "每日 " + timeText(sendTime);
            case WEEKLY -> "每周一 " + timeText(sendTime);
            case MONTHLY -> "每月 1 日 " + timeText(sendTime);
            case CRON -> "Cron " + (cronExpr == null || cronExpr.isBlank() ? "—" : cronExpr);
        };
    }

    private static String timeText(LocalTime sendTime) {
        return (sendTime == null ? LocalTime.of(8, 0) : sendTime).format(TIME_FORMAT);
    }
}
