package com.lvbosen.thermal.module.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 能效碳排四项年度指标卡。
 *
 * <p>年度值等于各月聚合值之和；系统能效按年度供热量与年度系统电量重算，
 * 不是 12 个月度 COP 的算术平均，避免各月电量不同导致的加权偏差。</p>
 */
@Data
@Schema(description = "能效碳排年度指标")
public class CarbonYearlyVO {

    @Schema(description = "统计年度", example = "2026")
    private int year;

    @Schema(description = "已聚合的月份数", example = "4")
    private int monthCount;

    @Schema(description = "首个有数据的月份，无数据时为空", example = "2026-08")
    private String startMonth;

    @Schema(description = "最后一个有数据的月份，无数据时为空", example = "2026-11")
    private String endMonth;

    @Schema(description = "年度供热量（GJ），等于各月供热量之和", example = "3589.7200")
    private BigDecimal heatGj;

    @Schema(description = "年度减碳量（tCO2），等于各月减碳量之和", example = "303.5887")
    private BigDecimal reductionT;

    @Schema(description = "系统综合能效 COP，按年度供热量与系统电量重算；无电量时为空", example = "3.5449")
    private BigDecimal systemCop;

    @Schema(description = "余热回收贡献（GJ），等于各月估算值之和", example = "1076.9174")
    private BigDecimal wasteHeatGj;

    @Schema(description = "年度减碳目标（tCO2），取当年行业基准的 REDUCTION 目标值；未配置时为空", example = "900.0000")
    private BigDecimal reductionTargetT;

    @Schema(description = "年累计减碳完成率（%），= 年度减碳量 ÷ 年度目标 × 100；未配置目标时为空", example = "33.7")
    private BigDecimal reductionCompletionRate;
}
