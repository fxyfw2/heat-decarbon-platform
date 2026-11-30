package com.lvbosen.thermal.module.analysis.energy.support;

/**
 * 分时能耗公共口径：系统总表标识、名称与计量单位。
 */
public final class EnergyConstants {

    /**
     * 系统总表的设备 ID；聚合表与页面查询均以 0 表示汇总行。
     */
    public static final long SYSTEM_TOTAL_DEVICE_ID = 0L;

    /**
     * 系统总表名称快照，与页面设备下拉的“系统总表”选项一致。
     */
    public static final String SYSTEM_TOTAL_DEVICE_NAME = "系统总表";

    /**
     * 电量计量单位。
     */
    public static final String UNIT = "kWh";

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

    private EnergyConstants() {
    }
}
