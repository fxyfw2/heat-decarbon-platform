package com.lvbosen.thermal.module.ops.health.support;

import com.lvbosen.thermal.module.ops.health.entity.OpsDeviceHealth;
import com.lvbosen.thermal.module.ops.health.enums.HealthBand;
import com.lvbosen.thermal.module.ops.health.enums.HealthDeviceType;
import com.lvbosen.thermal.module.ops.health.vo.HealthBreakdownVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthDetailVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthDeviceVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthRuleVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthTrendVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 健康评估实体、联合行与配置到 VO 的转换。
 */
public final class HealthViewConverter {

    private HealthViewConverter() {
    }

    public static HealthDeviceVO toVO(HealthDeviceRow row, BigDecimal lowScoreThreshold,
                                      String degradation, String openWorkOrderNo) {
        HealthDeviceVO vo = new HealthDeviceVO();
        fill(vo, row, lowScoreThreshold, degradation, openWorkOrderNo);
        return vo;
    }

    public static HealthDetailVO toDetail(HealthDeviceRow row, BigDecimal lowScoreThreshold,
                                          String degradation, String openWorkOrderNo,
                                          HealthAssessDetail detail, HealthRuleConfig rule,
                                          List<HealthTrendVO> history) {
        HealthDetailVO vo = new HealthDetailVO();
        fill(vo, row, lowScoreThreshold, degradation, openWorkOrderNo);
        vo.setVibration(row.getVibration());
        vo.setCurrentValue(row.getCurrentValue());
        vo.setBreakdown(toBreakdown(detail));
        vo.setRule(toRuleVO(rule));
        vo.setHistory(history);
        return vo;
    }

    public static HealthBreakdownVO toBreakdown(HealthAssessDetail detail) {
        if (detail == null) {
            return null;
        }
        HealthBreakdownVO vo = new HealthBreakdownVO();
        vo.setRuntimeScore(detail.getRuntimeScore());
        vo.setStartStopScore(detail.getStartStopScore());
        vo.setEfficiencyScore(detail.getEfficiencyScore());
        vo.setVibrationScore(detail.getVibrationScore());
        vo.setRuntimeWeight(detail.getRuntimeWeight());
        vo.setStartStopWeight(detail.getStartStopWeight());
        vo.setEfficiencyWeight(detail.getEfficiencyWeight());
        vo.setVibrationWeight(detail.getVibrationWeight());
        vo.setDegradation(detail.getDegradation());
        return vo;
    }

    public static HealthRuleVO toRuleVO(HealthRuleConfig rule) {
        HealthRuleVO vo = new HealthRuleVO();
        vo.setRuleName(rule.ruleName());
        vo.setRuntimeWeight(rule.runtimeWeight());
        vo.setStartStopWeight(rule.startStopWeight());
        vo.setEfficiencyWeight(rule.efficiencyWeight());
        vo.setVibrationWeight(rule.vibrationWeight());
        vo.setLowScoreThreshold(rule.lowScoreThreshold());
        vo.setRemainingLifeBaseYears(rule.remainingLifeBaseYears());
        vo.setFallback(rule.fallback());
        return vo;
    }

    public static HealthTrendVO toTrendVO(OpsDeviceHealth entity) {
        HealthTrendVO vo = new HealthTrendVO();
        vo.setAssessDate(entity.getAssessDate());
        vo.setHealthScore(entity.getHealthScore());
        vo.setEfficiencyCurrent(entity.getEfficiencyCurrent());
        vo.setRemainingLifeYears(entity.getRemainingLifeYears());
        return vo;
    }

    private static void fill(HealthDeviceVO vo, HealthDeviceRow row, BigDecimal lowScoreThreshold,
                             String degradation, String openWorkOrderNo) {
        HealthBand band = HealthBand.of(row.getHealthScore(), lowScoreThreshold);
        HealthDeviceType type = HealthDeviceType.fromCode(row.getTypeCode());
        vo.setDeviceId(row.getDeviceId());
        vo.setDeviceCode(row.getDeviceCode());
        vo.setDeviceName(row.getDeviceName());
        vo.setModel(row.getModel());
        vo.setInstallDate(row.getInstallDate());
        vo.setTypeCode(row.getTypeCode());
        vo.setTypeName(row.getTypeName());
        vo.setLocation(row.getLocation());
        vo.setRunStatus(row.getRunStatus());
        vo.setAssessDate(row.getAssessDate());
        vo.setHealthScore(row.getHealthScore());
        vo.setBand(band.name());
        vo.setBandLabel(band.getLabel());
        vo.setRunningHours(row.getRunningHours());
        vo.setStartStopCount(row.getStartStopCount());
        vo.setEfficiencyCurrent(row.getEfficiencyCurrent());
        vo.setEfficiencyRated(row.getEfficiencyRated());
        vo.setEfficiencyUnit(type == null ? "%" : type.getEfficiencyUnit());
        vo.setRemainingLifeYears(row.getRemainingLifeYears());
        vo.setSuggestion(row.getSuggestion());
        vo.setDegradation(degradation);
        vo.setLowScoreWarning(row.getHealthScore() != null
                && row.getHealthScore().compareTo(lowScoreThreshold) < 0);
        vo.setLowScoreThreshold(lowScoreThreshold);
        vo.setOpenWorkOrderNo(openWorkOrderNo);
    }
}
