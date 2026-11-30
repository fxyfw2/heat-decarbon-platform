package com.lvbosen.thermal.module.settlement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 结算单收益汇总。
 */
@Data
@Schema(description = "结算单收益汇总")
public class SettlementSummaryVO {

    @Schema(description = "项目总收益（元）", example = "28298.50")
    private BigDecimal totalIncome;

    @Schema(description = "【立民】分享（元）", example = "8489.55")
    private BigDecimal ownerShare;

    @Schema(description = "【绿执行】分享（元）", example = "19808.95")
    private BigDecimal investorShare;

    @Schema(description = "总节约标煤（tce）", example = "3.9500")
    private BigDecimal totalSavingTce;

    @Schema(description = "总减排量（tCO2）", example = "26.4800")
    private BigDecimal totalReductionTco2;
}
