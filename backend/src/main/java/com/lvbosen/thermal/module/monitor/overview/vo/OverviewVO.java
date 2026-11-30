package com.lvbosen.thermal.module.monitor.overview.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 运行总览指标响应：三组周期指标 + 能效监测。
 */
@Data
@Schema(description = "运行总览指标")
public class OverviewVO {

    @Schema(description = "统计周期编码：DAY / MONTH / YEAR", example = "DAY")
    private String period;

    @Schema(description = "统计周期名称：日 / 月 / 年", example = "日")
    private String periodLabel;

    @Schema(description = "统计起始日")
    private LocalDate startDate;

    @Schema(description = "统计截止日（统计锚点日）")
    private LocalDate endDate;

    @Schema(description = "统计锚点日；实时数据缺失时回退到最新聚合日期")
    private LocalDate anchorDate;

    @Schema(description = "节能指标")
    private OverviewSavingVO saving;

    @Schema(description = "减碳指标")
    private OverviewCarbonVO carbon;

    @Schema(description = "收益指标")
    private OverviewRevenueVO revenue;

    @Schema(description = "能效监测")
    private OverviewEfficiencyVO efficiency;
}
