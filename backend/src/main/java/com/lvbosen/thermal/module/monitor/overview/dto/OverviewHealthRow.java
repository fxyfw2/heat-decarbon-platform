package com.lvbosen.thermal.module.monitor.overview.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备最新健康评估中的效率行。
 */
@Data
public class OverviewHealthRow {

    private BigDecimal efficiencyCurrent;

    private BigDecimal efficiencyRated;

    private LocalDate assessDate;
}
