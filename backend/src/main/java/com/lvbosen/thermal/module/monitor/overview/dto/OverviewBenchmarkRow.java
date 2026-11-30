package com.lvbosen.thermal.module.monitor.overview.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 行业能效基准行，对应 {@code cfg_industry_benchmark}。
 */
@Data
public class OverviewBenchmarkRow {

    private String metricCode;

    private BigDecimal industryAvg;

    private BigDecimal industryAdvanced;

    private BigDecimal targetValue;
}
