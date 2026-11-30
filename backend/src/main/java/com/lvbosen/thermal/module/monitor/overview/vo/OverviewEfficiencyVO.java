package com.lvbosen.thermal.module.monitor.overview.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 总览能效监测指标及基准对照。
 *
 * <p>SCOP 与热泵 COP 按所选周期由供热量与电量实时计算；电锅炉效率取设备健康评估的
 * 最新当前效率，没有评估记录时返回 0。行业基准取 {@code cfg_industry_benchmark}
 * 的当年记录，缺失时基准字段为空。</p>
 */
@Data
@Schema(description = "总览能效监测指标")
public class OverviewEfficiencyVO {

    @Schema(description = "系统综合能效 SCOP")
    private BigDecimal scop;

    @Schema(description = "改造前系统能效基准，用于“未改进”对照")
    private BigDecimal scopBaseline;

    @Schema(description = "SCOP 行业均值")
    private BigDecimal scopIndustryAvg;

    @Schema(description = "SCOP 行业先进值")
    private BigDecimal scopIndustryAdvanced;

    @Schema(description = "热泵机组 COP")
    private BigDecimal heatPumpCop;

    @Schema(description = "热泵 COP 行业均值")
    private BigDecimal heatPumpCopIndustryAvg;

    @Schema(description = "热泵 COP 行业先进值")
    private BigDecimal heatPumpCopIndustryAdvanced;

    @Schema(description = "电锅炉效率，0-1 小数")
    private BigDecimal boilerEfficiency;

    @Schema(description = "电锅炉效率行业均值，0-1 小数")
    private BigDecimal boilerEfficiencyIndustryAvg;

    @Schema(description = "电锅炉效率行业先进值，0-1 小数")
    private BigDecimal boilerEfficiencyIndustryAdvanced;

    @Schema(description = "热泵机组区间平均功率（kW）")
    private BigDecimal heatPumpPowerKw;

    @Schema(description = "电锅炉区间平均功率（kW）")
    private BigDecimal boilerPowerKw;

    @Schema(description = "行业基准年份")
    private Integer benchmarkYear;

    @Schema(description = "设备效率取数的健康评估日期")
    private LocalDate healthAssessDate;
}
