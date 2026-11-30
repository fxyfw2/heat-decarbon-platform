package com.lvbosen.thermal.module.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 电锅炉系统分时计算行。
 */
@Data
@Schema(description = "电锅炉系统分时计算行")
public class SettlementBoilerTierVO {

    @Schema(description = "档位编码：SHARP / PEAK / FLAT / VALLEY / DEEP_VALLEY / TOTAL", example = "SHARP")
    private String tier;

    @Schema(description = "档位名称", example = "尖时")
    private String tierLabel;

    @Schema(description = "用电量（kWh）", example = "5.16")
    private BigDecimal energy;

    @Schema(description = "电费（元）", example = "6.24")
    private BigDecimal fee;
}
