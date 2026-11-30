package com.lvbosen.thermal.module.analysis.energy.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 分时能耗时间桶查询行：一个时间点（小时/日/月）的五个档位电量。
 */
@Data
public class EnergyBucketRow {

    /**
     * 时间点：小时为 yyyy-MM-dd HH:00，日为 yyyy-MM-dd，月为 yyyy-MM。
     */
    private String period;

    private BigDecimal sharpEnergy;

    private BigDecimal peakEnergy;

    private BigDecimal flatEnergy;

    private BigDecimal valleyEnergy;

    private BigDecimal deepValleyEnergy;
}
