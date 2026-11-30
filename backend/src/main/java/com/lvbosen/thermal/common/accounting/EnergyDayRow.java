package com.lvbosen.thermal.common.accounting;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 核算取数用的日能耗行：按日期与设备类型汇总五档电量。
 */
@Data
public class EnergyDayRow {

    private LocalDate statDate;

    /**
     * 设备类型编码：HEAT_PUMP / CIRCULATOR / BOILER。
     */
    private String typeCode;

    private BigDecimal sharpEnergy;

    private BigDecimal peakEnergy;

    private BigDecimal flatEnergy;

    private BigDecimal valleyEnergy;

    private BigDecimal deepValleyEnergy;
}
