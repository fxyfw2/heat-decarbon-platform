package com.lvbosen.thermal.module.monitor.overview.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 总览取数用的日运行行：热泵供热量与两路蒸汽流量。
 */
@Data
public class OverviewDailyRunRow {

    private LocalDate statDate;

    private BigDecimal heatSupplyGj;

    private BigDecimal boilerFlowKg;

    private BigDecimal hAreaFlowKg;
}
