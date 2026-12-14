package com.lvbosen.thermal.module.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 单月聚合点位：趋势图、对标折线与基准/实际排放柱图共用。
 *
 * <p>无聚合数据的月份仍返回占位行，{@code hasData = false} 且数值为 {@code null}，
 * 前端以断点或空柱绘制，不用 0 拉平曲线。</p>
 */
@Data
@Schema(description = "能效碳排月度点位")
public class CarbonMonthPointVO {

    @Schema(description = "统计月份 yyyy-MM", example = "2026-11")
    private String month;

    @Schema(description = "当月是否有聚合数据", example = "true")
    private boolean hasData;

    @Schema(description = "月度供热量（GJ）", example = "883.44")
    private BigDecimal heatGj;

    @Schema(description = "月度减碳量（tCO2）", example = "81.72")
    private BigDecimal reductionT;

    @Schema(description = "基准排放（tCO2）", example = "169.73")
    private BigDecimal baseEmission;

    @Schema(description = "实际排放（tCO2）", example = "88.01")
    private BigDecimal actualEmission;

    @Schema(description = "系统综合能效", example = "3.5449")
    private BigDecimal systemCop;

    @Schema(description = "行业均值能效", example = "3.1000")
    private BigDecimal industryAvgCop;

    @Schema(description = "行业先进能效", example = "4.2000")
    private BigDecimal industryAdvancedCop;

    @Schema(description = "余热回收贡献（GJ）", example = "265.03")
    private BigDecimal wasteHeatGj;
}
