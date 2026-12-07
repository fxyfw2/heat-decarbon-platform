package com.lvbosen.thermal.module.ops.health.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 当前生效的健康评分规则，供详情页展示权重与阈值来源。
 */
@Data
@Schema(description = "健康评分规则")
public class HealthRuleVO {

    @Schema(description = "规则名称", example = "热泵机组健康评分规则")
    private String ruleName;

    @Schema(description = "运行时长权重", example = "25.00")
    private BigDecimal runtimeWeight;

    @Schema(description = "启停次数权重", example = "25.00")
    private BigDecimal startStopWeight;

    @Schema(description = "效率劣化权重", example = "30.00")
    private BigDecimal efficiencyWeight;

    @Schema(description = "振动电流权重", example = "20.00")
    private BigDecimal vibrationWeight;

    @Schema(description = "低分阈值", example = "70.00")
    private BigDecimal lowScoreThreshold;

    @Schema(description = "剩余寿命基准年限", example = "15.00")
    private BigDecimal remainingLifeBaseYears;

    @Schema(description = "是否使用代码默认值（规则表缺失）", example = "false")
    private boolean fallback;
}
