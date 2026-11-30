package com.lvbosen.thermal.common.accounting;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 核算取数用的日运行行：热泵供热量与三路蒸汽流量。
 */
@Data
public class RunDayRow {

    private LocalDate statDate;

    private BigDecimal heatSupplyGj;

    private BigDecimal boilerFlowKg;

    private BigDecimal hAreaFlowKg;

    private BigDecimal terminalFlowKg;
}
