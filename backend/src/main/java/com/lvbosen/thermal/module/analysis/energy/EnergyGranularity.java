package com.lvbosen.thermal.module.analysis.energy;

/**
 * 分时能耗查询粒度。
 */
public enum EnergyGranularity {

    /**
     * 按小时：从测点历史值直接聚合。
     */
    HOUR,

    /**
     * 按日：读取分时能耗日聚合表。
     */
    DAY,

    /**
     * 按月：读取分时能耗月聚合表。
     */
    MONTH
}
