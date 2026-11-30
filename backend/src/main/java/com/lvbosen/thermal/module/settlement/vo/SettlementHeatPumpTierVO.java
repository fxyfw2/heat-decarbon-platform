package com.lvbosen.thermal.module.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 热泵系统分时计算行。
 */
@Data
@Schema(description = "热泵系统分时计算行")
public class SettlementHeatPumpTierVO {

    @Schema(description = "档位编码：SHARP / PEAK / FLAT / VALLEY / DEEP_VALLEY / TOTAL", example = "SHARP")
    private String tier;

    @Schema(description = "档位名称", example = "尖时")
    private String tierLabel;

    @Schema(description = "热泵用电量（kWh）", example = "1249.57")
    private BigDecimal heatPumpEnergy;

    @Schema(description = "水泵用电量（kWh）", example = "224.92")
    private BigDecimal pumpEnergy;

    @Schema(description = "电费（元）", example = "1510.48")
    private BigDecimal fee;
}
