package com.lvbosen.thermal.module.analysis.energy.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 分时能耗列表行。
 * <p>总能耗由五个分项实时求和，保证列表口径恒等；聚合表的 total_energy 供其他统计复用。</p>
 */
@Data
@Schema(description = "分时能耗列表行")
public class TimeSharingEnergyVO {

    @Schema(description = "时间点：小时为 yyyy-MM-dd HH:00，日为 yyyy-MM-dd，月为 yyyy-MM",
            example = "2026-11-30")
    private String time;

    @Schema(description = "总能耗（kWh）")
    private BigDecimal totalEnergy;

    @Schema(description = "尖时能耗（kWh）")
    private BigDecimal sharpEnergy;

    @Schema(description = "峰时能耗（kWh）")
    private BigDecimal peakEnergy;

    @Schema(description = "平时能耗（kWh）")
    private BigDecimal flatEnergy;

    @Schema(description = "谷时能耗（kWh）")
    private BigDecimal valleyEnergy;

    @Schema(description = "深谷时能耗（kWh）")
    private BigDecimal deepValleyEnergy;

    @Schema(description = "计量单位", example = "kWh")
    private String unit;
}
