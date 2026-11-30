package com.lvbosen.thermal.module.analysis.run.service;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * 运行数据聚合服务。
 */
public interface RunDataAggregationService {

    /**
     * 重算指定日期的时、日两种粒度。
     */
    void aggregateDay(LocalDate date);

    /**
     * 重算指定月份的月粒度。
     */
    void aggregateMonth(YearMonth month);
}
