package com.lvbosen.thermal.module.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 当月四维雷达：维度为三项能效比值与月度减碳量，系列为实际值与目标值。
 */
@Data
@Schema(description = "能效雷达")
public class CarbonRadarVO {

    @Schema(description = "雷达取数的月份；年度内无聚合数据时为空", example = "2026-11")
    private String month;

    @Schema(description = "四个维度，顺序固定为系统能效、热泵能效、锅炉效率、减碳量")
    private List<CarbonRadarDimensionVO> dimensions;
}
