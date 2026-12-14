package com.lvbosen.thermal.module.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 四维雷达图的单个维度：当月实际值与目标值，目标值取行业基准表配置。
 */
@Data
@Schema(description = "能效雷达维度")
public class CarbonRadarDimensionVO {

    @Schema(description = "指标编码", example = "SYSTEM_COP")
    private String code;

    @Schema(description = "维度名称", example = "系统综合能效")
    private String label;

    @Schema(description = "计量单位", example = "COP")
    private String unit;

    @Schema(description = "当月实际值；无评估或无数据时为空", example = "3.5449")
    private BigDecimal actual;

    @Schema(description = "目标值；行业基准未配置时为空", example = "3.6600")
    private BigDecimal target;
}
