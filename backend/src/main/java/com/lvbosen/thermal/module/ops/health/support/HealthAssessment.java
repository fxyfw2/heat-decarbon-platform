package com.lvbosen.thermal.module.ops.health.support;

import com.lvbosen.thermal.module.ops.health.enums.HealthBand;

import java.math.BigDecimal;

/**
 * 一次健康评估的完整结果。
 */
public record HealthAssessment(
        HealthBreakdown breakdown,
        BigDecimal healthScore,
        BigDecimal remainingLifeYears,
        BigDecimal lowScoreThreshold,
        HealthBand band,
        String suggestion,
        boolean lowScoreWarning
) {
}
