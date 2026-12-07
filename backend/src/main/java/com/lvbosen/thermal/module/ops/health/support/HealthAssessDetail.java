package com.lvbosen.thermal.module.ops.health.support;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 评分构成明细，序列化后写入 {@code ops_device_health.assess_detail}。
 *
 * <p>字段扁平化便于 SQL 演示数据直接书写与前端详情页逐项展示；权重为归一化后的百分比。</p>
 */
@Data
public class HealthAssessDetail {

    private BigDecimal runtimeScore;

    private BigDecimal startStopScore;

    private BigDecimal efficiencyScore;

    private BigDecimal vibrationScore;

    private BigDecimal runtimeWeight;

    private BigDecimal startStopWeight;

    private BigDecimal efficiencyWeight;

    private BigDecimal vibrationWeight;

    private String degradation;

    public static HealthAssessDetail from(HealthBreakdown breakdown) {
        HealthAssessDetail detail = new HealthAssessDetail();
        detail.setRuntimeScore(breakdown.runtimeScore());
        detail.setStartStopScore(breakdown.startStopScore());
        detail.setEfficiencyScore(breakdown.efficiencyScore());
        detail.setVibrationScore(breakdown.vibrationScore());
        detail.setRuntimeWeight(breakdown.runtimeWeight());
        detail.setStartStopWeight(breakdown.startStopWeight());
        detail.setEfficiencyWeight(breakdown.efficiencyWeight());
        detail.setVibrationWeight(breakdown.vibrationWeight());
        detail.setDegradation(breakdown.degradation());
        return detail;
    }
}
