package com.lvbosen.thermal.module.ops.health.support;

import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.ops.health.enums.HealthBand;
import com.lvbosen.thermal.module.ops.health.enums.HealthDeviceType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 健康评分计算器：纯函数，不依赖数据库与登录上下文，便于静态审查与后续单测。
 *
 * <p>评分 = 运行时长分 × 权重 + 启停分 × 权重 + 效率分 × 权重 + 振动电流分 × 权重。
 * 四个分项均为百分制，权重来自设备类型规则并按合计归一化，因此配置不合计为 100 也不会越界。
 * 健康分低于阈值判为红色预警；70 至 85 为黄色关注；85 及以上为绿色健康。</p>
 *
 * <p>剩余寿命 = max(0, 设计年限 − 已用年限) × 健康分 ÷ 100，保留 1 位小数；
 * 这是按健康分折算可用年限的规则估算，不是基于失效物理模型的寿命预测（ADR-0013）。</p>
 */
public final class HealthScoreCalculator {

    private static final double HOURS_PER_YEAR = 8760.0;

    private static final int SUGGESTION_MAX_LENGTH = 500;

    private HealthScoreCalculator() {
    }

    public static HealthAssessment assess(HealthFeature feature, HealthRuleConfig rule,
                                          DevDevice device, HealthDeviceType type) {
        HealthBreakdown breakdown = breakdown(feature, rule, device, type);
        double total = weightedTotal(breakdown);
        BigDecimal healthScore = round(total, 2);
        BigDecimal threshold = effectiveThreshold(rule);
        double designYears = designYears(rule, device);
        double usedYears = safe(feature.runningHours()) / HOURS_PER_YEAR;
        double remaining = Math.max(0, designYears - usedYears) * total / 100.0;
        BigDecimal remainingLife = round(remaining, 1);
        HealthBand band = HealthBand.of(healthScore, threshold);
        String suggestion = suggestion(healthScore, threshold, type);
        boolean lowScoreWarning = healthScore.compareTo(threshold) < 0;
        return new HealthAssessment(breakdown, healthScore, remainingLife, threshold,
                band, suggestion, lowScoreWarning);
    }

    public static HealthBreakdown breakdown(HealthFeature feature, HealthRuleConfig rule,
                                            DevDevice device, HealthDeviceType type) {
        double designYears = designYears(rule, device);
        double[] weights = normalizedWeights(rule);

        double runtimeScore = clamp(100.0 * (1 - safe(feature.runningHours())
                / (designYears * HOURS_PER_YEAR)), 0, 100);
        double startCapacity = designYears * type.getAnnualStartLimit();
        double startStopScore = clamp(100.0 * (1 - feature.startStopCount() / startCapacity), 0, 100);
        double efficiencyScore = efficiencyScore(feature.efficiencyCurrent(), feature.efficiencyRated());
        double vibrationScore = vibrationScore(feature.vibration(), feature.currentValue(),
                type.getVibrationReference());

        String degradation = degradation(runtimeScore, startStopScore, efficiencyScore, vibrationScore,
                feature, designYears, type);
        return new HealthBreakdown(
                round(runtimeScore, 2),
                round(startStopScore, 2),
                round(efficiencyScore, 2),
                round(vibrationScore, 2),
                round(weights[0], 2),
                round(weights[1], 2),
                round(weights[2], 2),
                round(weights[3], 2),
                degradation
        );
    }

    private static double weightedTotal(HealthBreakdown breakdown) {
        return (breakdown.runtimeScore().doubleValue() * breakdown.runtimeWeight().doubleValue()
                + breakdown.startStopScore().doubleValue() * breakdown.startStopWeight().doubleValue()
                + breakdown.efficiencyScore().doubleValue() * breakdown.efficiencyWeight().doubleValue()
                + breakdown.vibrationScore().doubleValue() * breakdown.vibrationWeight().doubleValue())
                / 100.0;
    }

    private static double[] normalizedWeights(HealthRuleConfig rule) {
        double runtime = positive(rule.runtimeWeight());
        double startStop = positive(rule.startStopWeight());
        double efficiency = positive(rule.efficiencyWeight());
        double vibration = positive(rule.vibrationWeight());
        double sum = runtime + startStop + efficiency + vibration;
        if (sum <= 0) {
            runtime = HealthRuleDefaults.DEFAULT_RUNTIME_WEIGHT.doubleValue();
            startStop = HealthRuleDefaults.DEFAULT_START_STOP_WEIGHT.doubleValue();
            efficiency = HealthRuleDefaults.DEFAULT_EFFICIENCY_WEIGHT.doubleValue();
            vibration = HealthRuleDefaults.DEFAULT_VIBRATION_WEIGHT.doubleValue();
            sum = runtime + startStop + efficiency + vibration;
        }
        return new double[]{
                runtime * 100.0 / sum,
                startStop * 100.0 / sum,
                efficiency * 100.0 / sum,
                vibration * 100.0 / sum
        };
    }

    private static double efficiencyScore(BigDecimal current, BigDecimal rated) {
        if (current == null || rated == null || rated.compareTo(BigDecimal.ZERO) <= 0) {
            return 100.0;
        }
        return clamp(100.0 * current.doubleValue() / rated.doubleValue(), 0, 100);
    }

    private static double vibrationScore(BigDecimal vibration, BigDecimal currentPercent,
                                         BigDecimal vibrationReference) {
        boolean hasVibration = vibration != null;
        boolean hasCurrent = currentPercent != null;
        if (!hasVibration && !hasCurrent) {
            return 100.0;
        }
        double total = 0;
        int count = 0;
        if (hasVibration) {
            double reference = Math.max(vibrationReference.doubleValue(), 0.0001);
            double value = Math.max(vibration.doubleValue(), 0);
            if (value <= reference) {
                total += 100;
            } else if (value >= reference * 1.6) {
                total += 0;
            } else {
                total += 100 * (reference * 1.6 - value) / (reference * 0.6);
            }
            count++;
        }
        if (hasCurrent) {
            double value = currentPercent.doubleValue();
            if (value <= 100) {
                total += 100;
            } else if (value >= 160) {
                total += 0;
            } else {
                total += 100 * (160 - value) / 60;
            }
            count++;
        }
        return clamp(total / count, 0, 100);
    }

    private static String degradation(double runtimeScore, double startStopScore,
                                      double efficiencyScore, double vibrationScore,
                                      HealthFeature feature, double designYears,
                                      HealthDeviceType type) {
        List<String> issues = new ArrayList<>();
        if (runtimeScore < 70) {
            double usedRatio = designYears <= 0 ? 100
                    : safe(feature.runningHours()) / (designYears * HOURS_PER_YEAR) * 100;
            issues.add("运行时长已达设计寿命的 " + formatOne(usedRatio) + "%");
        }
        if (startStopScore < 60) {
            issues.add("累计启停 " + feature.startStopCount() + " 次，超出设计基线");
        }
        if (efficiencyScore < 90) {
            issues.add("效率低于额定值 " + formatOne(100 - efficiencyScore) + "%");
        }
        if (vibrationScore < 70) {
            String vibration = feature.vibration() == null
                    ? "振动值" : "振动 " + formatTwo(feature.vibration().doubleValue()) + " mm/s";
            String current = feature.currentValue() == null
                    ? "电流负载" : "电流负载 " + formatTwo(feature.currentValue().doubleValue()) + "%";
            issues.add(vibration + "、" + current + " 偏离参考值");
        }
        if (issues.isEmpty()) {
            return "运行时长、启停次数、效率与振动电流均在正常区间，无明显劣化";
        }
        return String.join("；", issues) + "，建议重点关注" + focusOf(type) + "。";
    }

    private static String suggestion(BigDecimal healthScore, BigDecimal threshold, HealthDeviceType type) {
        String base;
        if (healthScore.compareTo(threshold) < 0) {
            base = "健康分低于预警阈值，建议立即安排检修并复测关键特征";
        } else if (healthScore.compareTo(HealthRuleDefaults.MAINTENANCE_THRESHOLD) < 0) {
            base = "存在劣化趋势，建议列入本季检修计划";
        } else {
            base = "运行状态正常，建议按季度巡检";
        }
        String suggestion = base + "，重点检查" + focusOf(type) + "。";
        return suggestion.length() > SUGGESTION_MAX_LENGTH
                ? suggestion.substring(0, SUGGESTION_MAX_LENGTH)
                : suggestion;
    }

    private static String focusOf(HealthDeviceType type) {
        return switch (type) {
            case HEAT_PUMP -> "换热器、冷媒量与压缩机";
            case BOILER -> "电极、给水系统与振动";
            case CIRCULATOR -> "轴承、机械密封与叶轮";
            case WASTE_HEAT -> "换热面积灰与水流量";
        };
    }

    private static double designYears(HealthRuleConfig rule, DevDevice device) {
        Integer deviceYears = device.getDesignLifeYears();
        if (deviceYears != null && deviceYears > 0) {
            return deviceYears;
        }
        if (rule.remainingLifeBaseYears() != null
                && rule.remainingLifeBaseYears().compareTo(BigDecimal.ZERO) > 0) {
            return rule.remainingLifeBaseYears().doubleValue();
        }
        return HealthRuleDefaults.DEFAULT_BASE_YEARS.doubleValue();
    }

    private static BigDecimal effectiveThreshold(HealthRuleConfig rule) {
        if (rule.lowScoreThreshold() != null
                && rule.lowScoreThreshold().compareTo(BigDecimal.ZERO) > 0) {
            return rule.lowScoreThreshold();
        }
        return HealthRuleDefaults.LOW_SCORE_THRESHOLD;
    }

    private static double positive(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) <= 0 ? 0 : value.doubleValue();
    }

    private static double safe(BigDecimal value) {
        return value == null ? 0 : value.doubleValue();
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static BigDecimal round(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
    }

    private static String formatOne(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    private static String formatTwo(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
