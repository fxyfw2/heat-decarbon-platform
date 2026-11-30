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

    @Schema(description = "水泵电费（元），正式单据明细归档使用，版面与热泵电费合并展示", example = "271.00")
    private BigDecimal pumpFee;

    @Schema(description = "电费（元），热泵与水泵合计", example = "1510.48")
    private BigDecimal fee;
}
