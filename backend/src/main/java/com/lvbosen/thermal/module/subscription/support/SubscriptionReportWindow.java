package com.lvbosen.thermal.module.subscription.support;

import com.lvbosen.thermal.module.subscription.enums.SubscriptionPeriod;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 报表取数区间：按订阅周期取最近一个完整周期。
 *
 * <p>每日报取昨日，周报取上周一至周日，月报取上一个自然月，自定义周期取最近 7 天
 * （含昨日）。报表在发送时刻生成，覆盖的数据区间不随生成耗时漂移。</p>
 *
 * @param startDate 起始日（含）
 * @param endDate   截止日（含）
 * @param label     展示用区间文案
 */
public record SubscriptionReportWindow(LocalDate startDate, LocalDate endDate, String label) {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    public static SubscriptionReportWindow of(SubscriptionPeriod period, LocalDate today) {
        return switch (period) {
            case DAILY -> {
                LocalDate date = today.minusDays(1);
                yield new SubscriptionReportWindow(date, date, date.format(DATE));
            }
            case WEEKLY -> {
                LocalDate start = today.with(DayOfWeek.MONDAY).minusWeeks(1);
                LocalDate end = start.plusDays(6);
                yield new SubscriptionReportWindow(start, end,
                        start.format(DATE) + " ~ " + end.format(DATE));
            }
            case MONTHLY -> {
                LocalDate lastMonth = today.minusMonths(1).withDayOfMonth(1);
                LocalDate start = lastMonth;
                LocalDate end = lastMonth.withDayOfMonth(lastMonth.lengthOfMonth());
                yield new SubscriptionReportWindow(start, end, lastMonth.format(MONTH));
            }
            case CRON -> {
                LocalDate end = today.minusDays(1);
                LocalDate start = end.minusDays(6);
                yield new SubscriptionReportWindow(start, end,
                        start.format(DATE) + " ~ " + end.format(DATE));
            }
        };
    }
}
