package com.lvbosen.thermal.module.monitor.overview.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 总览取数用的日能耗行：按日期与设备类型汇总五档电量。
 */
@Data
public class OverviewDailyEnergyRow {

    private LocalDate statDate;

    /**
     * 设备类型编码，如 HEAT_PUMP / CIRCULATOR / BOILER。
     */
    private String typeCode;

    private BigDecimal totalEnergy;

    private BigDecimal sharpEnergy;

    private BigDecimal peakEnergy;

    private BigDecimal flatEnergy;

    private BigDecimal valleyEnergy;

    private BigDecimal deepValleyEnergy;
}
