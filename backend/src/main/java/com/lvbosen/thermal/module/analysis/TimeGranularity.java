package com.lvbosen.thermal.module.analysis;

/**
 * 分析页统一时间粒度。
 *
 * <p>分时能耗、能耗数据与运行数据共用同一套粒度定义，配套的默认值与
 * 区间上限见 {@link com.lvbosen.thermal.module.analysis.support.TimeRanges}，
 * 避免三个页面出现“时粒度天数不同”这类隐性差异。</p>
 */
public enum TimeGranularity {

    /**
     * 按小时：逐小时区间值或小时聚合值。
     */
    HOUR,

    /**
     * 按日：当日累计值。
     */
    DAY,

    /**
     * 按月：当月累计值。
     */
    MONTH
}
