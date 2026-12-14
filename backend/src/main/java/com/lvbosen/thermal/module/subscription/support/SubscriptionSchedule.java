package com.lvbosen.thermal.module.subscription.support;

import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionPeriod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * 订阅到期判定。
 *
 * <p>定时任务每分钟扫描一次，按周期推导“最近应发时点”：每日为当天发送时刻，每周为本周一，
 * 每月为本月 1 日，自定义周期由 cron 表达式匹配当前分钟。只有最近应发时点落在补发宽限窗口内、
 * 且尚未发送过该时点的订阅才会触发，避免应用停机数日后重启时集中补发历史报表。</p>
 *
 * <p>停用的订阅不参与扫描；立即发送由命令服务单独触发，不受启停限制。</p>
 */
@Slf4j
public final class SubscriptionSchedule {

    private static final LocalTime DEFAULT_SEND_TIME = LocalTime.of(8, 0);

    private SubscriptionSchedule() {
    }

    /**
     * 是否应在当前时刻触发定时发送。
     */
    public static boolean isDue(MsgSubscription subscription, LocalDateTime now, int graceMinutes) {
        SubscriptionPeriod period = parsePeriod(subscription.getPeriodType());
        if (period == null) {
            return false;
        }
        LocalDateTime slot = latestSlot(period, subscription.getSendTime(),
                subscription.getCronExpr(), now);
        if (slot == null) {
            return false;
        }
        long elapsedMinutes = Duration.between(slot, now).toMinutes();
        if (elapsedMinutes < 0 || elapsedMinutes > graceMinutes) {
            return false;
        }
        LocalDateTime lastSendTime = subscription.getLastSendTime();
        return lastSendTime == null || lastSendTime.isBefore(slot);
    }

    /**
     * 最近一个应发时点；自定义周期在当前分钟不匹配时返回 {@code null}。
     */
    private static LocalDateTime latestSlot(SubscriptionPeriod period, LocalTime sendTime,
                                           String cronExpr, LocalDateTime now) {
        LocalTime time = sendTime == null ? DEFAULT_SEND_TIME : sendTime;
        LocalDate today = now.toLocalDate();
        return switch (period) {
            case DAILY -> {
                LocalDateTime candidate = today.atTime(time);
                yield candidate.isAfter(now) ? candidate.minusDays(1) : candidate;
            }
            case WEEKLY -> {
                LocalDateTime candidate = today.with(DayOfWeek.MONDAY).atTime(time);
                yield candidate.isAfter(now) ? candidate.minusWeeks(1) : candidate;
            }
            case MONTHLY -> {
                LocalDateTime candidate = today.withDayOfMonth(1).atTime(time);
                yield candidate.isAfter(now) ? candidate.minusMonths(1) : candidate;
            }
            case CRON -> cronSlot(cronExpr, now);
        };
    }

    private static LocalDateTime cronSlot(String cronExpr, LocalDateTime now) {
        if (cronExpr == null || cronExpr.isBlank()) {
            return null;
        }
        try {
            CronExpression expression = CronExpression.parse(cronExpr.trim());
            LocalDateTime minute = now.truncatedTo(ChronoUnit.MINUTES);
            LocalDateTime next = expression.next(minute.minusMinutes(1));
            return minute.equals(next) ? minute : null;
        } catch (IllegalArgumentException ex) {
            log.warn("订阅 cron 表达式不合法，跳过本次扫描：expr={}", cronExpr);
            return null;
        }
    }

    private static SubscriptionPeriod parsePeriod(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        try {
            return SubscriptionPeriod.valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            log.warn("订阅周期编码不合法，跳过本次扫描：periodType={}", code);
            return null;
        }
    }
}
