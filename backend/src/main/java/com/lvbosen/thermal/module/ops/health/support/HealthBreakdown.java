package com.lvbosen.thermal.module.ops.health.support;

import java.math.BigDecimal;

/**
 * 评分构成：四个分项的得分、归一化权重与劣化描述。
 */
public record HealthBreakdown(
        BigDecimal runtimeScore,
        BigDecimal startStopScore,
        BigDecimal efficiencyScore,
        BigDecimal vibrationScore,
        BigDecimal runtimeWeight,
        BigDecimal startStopWeight,
        BigDecimal efficiencyWeight,
        BigDecimal vibrationWeight,
        String degradation
) {
}
