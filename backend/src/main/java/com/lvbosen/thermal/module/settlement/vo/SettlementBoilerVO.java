package com.lvbosen.thermal.module.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 电锅炉系统节费计算（GH 区）。
 */
@Data
@Schema(description = "电锅炉系统节费计算")
public class SettlementBoilerVO {

    @Schema(description = "覆盖范围", example = "GH")
    private String areaScope;

    @Schema(description = "锅炉蒸汽产量（t）", example = "100.42")
    private BigDecimal steamOutputT;

    @Schema(description = "五档与总计行")
    private List<SettlementBoilerTierVO> rows;

    @Schema(description = "节费收益（元）", example = "7613.96")
    private BigDecimal savingIncome;

    @Schema(description = "折算系数与燃气单价说明")
    private String coefficientDesc;

    @Schema(description = "收益计算式")
    private String formulaDesc;
}
