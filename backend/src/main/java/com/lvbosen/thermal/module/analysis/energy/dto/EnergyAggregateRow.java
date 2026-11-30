package com.lvbosen.thermal.module.analysis.energy.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 分时能耗聚合行：按设备与时间桶汇总的五个档位电量。
 */
@Data
public class EnergyAggregateRow {

    private Long deviceId;

    private String deviceName;

    /**
     * 时间桶：日为 yyyy-MM-dd，月为 yyyy-MM。
     */
    private String period;

    private BigDecimal sharpEnergy;

    private BigDecimal peakEnergy;

    private BigDecimal flatEnergy;

    private BigDecimal valleyEnergy;

    private BigDecimal deepValleyEnergy;
}
