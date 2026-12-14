package com.lvbosen.thermal.module.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 系统能效对标：12 个月实际值与行业均值/先进值，以及当月四维雷达。
 *
 * <p>月度点位与 {@link CarbonTrendVO} 共用同一结构，基准/实际排放柱图直接取
 * {@code baseEmission} 与 {@code actualEmission}，保证三张子图同源。</p>
 */
@Data
@Schema(description = "能效对标")
public class CarbonBenchmarkVO {

    @Schema(description = "统计年度", example = "2026")
    private int year;

    @Schema(description = "行业基准年份，取当年基准行；未配置基准时为空", example = "2026")
    private Integer benchmarkYear;

    @Schema(description = "1 至 12 月点位，含能效与排放数据")
    private List<CarbonMonthPointVO> months;

    @Schema(description = "当月四维雷达")
    private CarbonRadarVO radar;
}
