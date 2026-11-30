package com.lvbosen.thermal.module.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 热泵系统节费计算（GH 区）。
 */
@Data
@Schema(description = "热泵系统节费计算")
public class SettlementHeatPumpVO {

    @Schema(description = "覆盖范围", example = "GH")
    private String areaScope;

    @Schema(description = "热泵供应热量（GJ）", example = "85.10")
    private BigDecimal heatSupplyGj;

    @Schema(description = "五档与总计行")
    private List<SettlementHeatPumpTierVO> rows;

    @Schema(description = "水泵电费合计（元）", example = "1084.00")
    private BigDecimal pumpFee;

    @Schema(description = "节费收益（元）", example = "7713.32")
    private BigDecimal savingIncome;

    @Schema(description = "收益计算式")
    private String formulaDesc;
}
