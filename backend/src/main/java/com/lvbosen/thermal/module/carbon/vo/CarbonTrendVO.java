package com.lvbosen.thermal.module.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 月度供热量与减碳量趋势：固定返回统计年度的 12 个点位。
 */
@Data
@Schema(description = "能效碳排月度趋势")
public class CarbonTrendVO {

    @Schema(description = "统计年度", example = "2026")
    private int year;

    @Schema(description = "1 至 12 月点位，无数据的月份 hasData=false")
    private List<CarbonMonthPointVO> months;
}
