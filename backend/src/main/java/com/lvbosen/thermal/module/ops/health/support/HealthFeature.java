package com.lvbosen.thermal.module.ops.health.support;

import java.math.BigDecimal;

/**
 * 健康评分使用的特征快照。
 *
 * <p>运行时长与启停次数来自设备累计值；效率、振动与电流取最近一次评估快照，
 * 无历史快照时由设备役龄与类型基准估算（ADR-0013）。</p>
 */
public record HealthFeature(
        BigDecimal runningHours,
        int startStopCount,
        BigDecimal efficiencyCurrent,
        BigDecimal efficiencyRated,
        BigDecimal vibration,
        BigDecimal currentValue
) {
}
