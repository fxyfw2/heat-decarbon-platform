package com.lvbosen.thermal.module.ops.health.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 健康评分构成，逐项展示分项得分与权重。
 */
@Data
@Schema(description = "健康评分构成")
public class HealthBreakdownVO {

    @Schema(description = "运行时长得分", example = "85.18")
    private BigDecimal runtimeScore;

    @Schema(description = "启停次数得分", example = "89.00")
    private BigDecimal startStopScore;

    @Schema(description = "效率劣化得分", example = "95.65")
    private BigDecimal efficiencyScore;

    @Schema(description = "振动电流得分", example = "100.00")
    private BigDecimal vibrationScore;

    @Schema(description = "运行时长权重（归一化后）", example = "25.00")
    private BigDecimal runtimeWeight;

    @Schema(description = "启停次数权重（归一化后）", example = "25.00")
    private BigDecimal startStopWeight;

    @Schema(description = "效率劣化权重（归一化后）", example = "30.00")
    private BigDecimal efficiencyWeight;

    @Schema(description = "振动电流权重（归一化后）", example = "20.00")
    private BigDecimal vibrationWeight;

    @Schema(description = "劣化描述")
    private String degradation;
}
