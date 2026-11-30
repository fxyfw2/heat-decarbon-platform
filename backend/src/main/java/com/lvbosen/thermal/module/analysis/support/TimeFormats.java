package com.lvbosen.thermal.module.analysis.support;

import com.lvbosen.thermal.module.analysis.TimeGranularity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 分析页时间桶的展示格式。
 *
 * <p>时/日/月三种粒度的格式在一处定义，分时能耗、能耗数据与运行数据共用，
 * 避免同一粒度在不同页面出现“HH:00”与“HH:mm”两种写法。</p>
 */
public final class TimeFormats {

    private static final DateTimeFormatter HOUR_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private TimeFormats() {
    }

    /**
     * 按粒度格式化聚合时间桶：时到小时、日到日、月到月。
     */
    public static String format(LocalDateTime time, TimeGranularity granularity) {
        return switch (granularity) {
            case HOUR -> time.format(HOUR_FORMAT);
            case DAY -> time.toLocalDate().toString();
            case MONTH -> time.format(MONTH_FORMAT);
        };
    }
}
