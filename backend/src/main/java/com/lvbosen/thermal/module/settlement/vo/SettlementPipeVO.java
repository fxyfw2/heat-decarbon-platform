package com.lvbosen.thermal.module.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管网系统节费计算（H 区）。
 */
@Data
@Schema(description = "管网系统节费计算")
public class SettlementPipeVO {

    @Schema(description = "覆盖范围", example = "H")
    private String areaScope;

    @Schema(description = "生产蒸汽量（t）", example = "396.92")
    private BigDecimal producedSteamT;

    @Schema(description = "使用蒸汽量（t）", example = "378.95")
    private BigDecimal usedSteamT;

    @Schema(description = "改造前管网损耗比例（小数）", example = "0.12")
    private BigDecimal lossBefore;

    @Schema(description = "改造后管网损耗比例（小数）", example = "0.07")
    private BigDecimal lossAfter;

    @Schema(description = "改造前蒸汽单价（元/t）", example = "260.00")
    private BigDecimal steamPrice;

    @Schema(description = "节约汽量（t）", example = "19.85")
    private BigDecimal savedSteamT;

    @Schema(description = "节费收益（元）", example = "5161.00")
    private BigDecimal savingIncome;

    @Schema(description = "收益计算式")
    private String formulaDesc;
}
