package com.lvbosen.thermal.module.analysis.dto;

/**
 * 数据分析导出类型，与设计文档 §6.2 的统一导出入口对应。
 */
public enum AnalysisExportType {

    /**
     * 分时能耗：时间 × 五档电量。
     */
    TIME_SHARING,

    /**
     * 能耗数据：时间 × 各计量电表 + 系统总表。
     */
    ENERGY_BY_DEVICE,

    /**
     * 运行数据：时间 × 供热量与四路蒸汽流量。
     */
    RUN_DATA
}
