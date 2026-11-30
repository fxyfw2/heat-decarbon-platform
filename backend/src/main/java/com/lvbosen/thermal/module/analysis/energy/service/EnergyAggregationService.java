package com.lvbosen.thermal.module.analysis.energy.service;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * 分时能耗聚合服务：从测点历史值按固定分时时段归集日/月电量。
 */
public interface EnergyAggregationService {

    /**
     * 重算指定日期的设备日聚合与系统总表；无原始数据时清空该日聚合。
     */
    void aggregateDay(LocalDate date);

    /**
     * 重算指定月份的设备月聚合与系统总表；数据源为日聚合表。
     */
    void aggregateMonth(YearMonth month);
}
