package com.lvbosen.thermal.module.analysis.support;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.analysis.TimeGranularity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * 分析页查询区间的公共口径。
 *
 * <p>分时能耗、能耗数据与运行数据共用同一套粒度默认值与区间上限，避免三个页面
 * 出现“时粒度天数不同”这类隐性差异。服务端是最终校验方，前端只做即时提示。</p>
 */
public final class TimeRanges {

    /**
     * 时粒度单次查询的日期跨度上限（含首尾）。
     */
    public static final int HOUR_MAX_DAYS = 31;

    /**
     * 日粒度单次查询的日期跨度上限（含首尾）。
     */
    public static final int DAY_MAX_DAYS = 366;

    /**
     * 月粒度单次查询的月份跨度上限（含首尾）。
     */
    public static final int MONTH_MAX_MONTHS = 60;

    private TimeRanges() {
    }

    /**
     * 粒度为空时按日粒度处理，与页面默认选中“日”一致。
     */
    public static TimeGranularity normalize(TimeGranularity granularity) {
        return granularity == null ? TimeGranularity.DAY : granularity;
    }

    /**
     * 校验日期区间非空且有序；不做跨度限制，供按区间汇总等内部取数使用。
     */
    public static void requireOrdered(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择查询日期区间");
        }
        if (start.isAfter(end)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "开始日期不能晚于结束日期");
        }
    }

    /**
     * 校验日期区间与粒度；区间上限按最坏情况（逐小时）控制单次查询规模。
     */
    public static void validate(LocalDate start, LocalDate end, TimeGranularity granularity) {
        requireOrdered(start, end);

        long days = ChronoUnit.DAYS.between(start, end) + 1;
        switch (normalize(granularity)) {
            case HOUR -> {
                if (days > HOUR_MAX_DAYS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "时粒度查询区间不能超过 31 天");
                }
            }
            case DAY -> {
                if (days > DAY_MAX_DAYS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "日粒度查询区间不能超过 366 天");
                }
            }
            case MONTH -> {
                long months = ChronoUnit.MONTHS.between(
                        start.withDayOfMonth(1), end.withDayOfMonth(1)) + 1;
                if (months > MONTH_MAX_MONTHS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "月粒度查询区间不能超过 60 个月");
                }
            }
        }
    }

    /**
     * 粒度对应的查询起始时刻：时/日为当日零点，月为所在月首日零点。
     */
    public static LocalDateTime startTime(LocalDate start, TimeGranularity granularity) {
        return normalize(granularity) == TimeGranularity.MONTH
                ? YearMonth.from(start).atDay(1).atStartOfDay()
                : start.atStartOfDay();
    }

    /**
     * 粒度对应的查询结束时刻（左闭右开）：时/日为次日零点，月为次月首日零点。
     */
    public static LocalDateTime endTime(LocalDate end, TimeGranularity granularity) {
        return normalize(granularity) == TimeGranularity.MONTH
                ? YearMonth.from(end).plusMonths(1).atDay(1).atStartOfDay()
                : end.plusDays(1).atStartOfDay();
    }
}
