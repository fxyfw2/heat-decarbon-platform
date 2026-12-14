package com.lvbosen.thermal.module.carbon.service;

/**
 * 能效碳排月度聚合服务。
 *
 * <p>按自然月复用公共核算内核（{@code SavingCalculator}），把供热量、电耗、基准燃气量
 * 与排放因子固化为 {@code stat_monthly_efficiency} 与 {@code stat_carbon_accounting} 两行，
 * 年度指标只对这两张表求和，保证“年度指标 = 月度聚合之和”。</p>
 */
public interface CarbonAggregateService {

    /**
     * 重算指定年度 1 至 12 月的聚合结果，已存在的月份按月份更新。
     *
     * @return 实际写入或更新的月份数
     */
    int aggregateYear(int year);
}
