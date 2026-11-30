package com.lvbosen.thermal.module.analysis.run.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运行数据聚合行，与 {@code stat_run_data} 的展示字段对应。
 */
@Data
public class RunDataRow {

    private LocalDateTime statTime;

    private BigDecimal heatSupplyGj;

    private BigDecimal gAreaFlowKg;

    private BigDecimal hAreaFlowKg;

    private BigDecimal boilerFlowKg;

    private BigDecimal terminalFlowKg;
}
