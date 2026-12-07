package com.lvbosen.thermal.module.ops.health.support;

import java.math.BigDecimal;

/**
 * 生效的健康评分规则。
 *
 * <p>权重来自 {@code ops_health_rule}，允许不合计为 100，计算时按合计归一化；
 * 规则缺失时 {@code fallback = true}，使用代码默认值与参数表阈值。</p>
 */
public record HealthRuleConfig(
        String ruleName,
        BigDecimal runtimeWeight,
        BigDecimal startStopWeight,
        BigDecimal efficiencyWeight,
        BigDecimal vibrationWeight,
        BigDecimal lowScoreThreshold,
        BigDecimal remainingLifeBaseYears,
        boolean fallback
) {
}
