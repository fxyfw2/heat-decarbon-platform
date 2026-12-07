package com.lvbosen.thermal.module.ops.health.support;

import com.lvbosen.thermal.module.ops.health.enums.HealthDeviceType;

import java.math.BigDecimal;

/**
 * 健康评分默认参数。
 *
 * <p>权重与低分阈值优先取 {@code ops_health_rule}，参数缺失时回退到这里；
 * 年度启停上限与振动参考值属于设备类型固有属性，放在 {@link HealthDeviceType}。</p>
 */
public final class HealthRuleDefaults {

    /**
     * 全局低分阈值参数键，与 {@code db/data.sql} 的 {@code sys_param} 种子一致。
     */
    public static final String PARAM_LOW_SCORE_THRESHOLD = "health.low.score.threshold";

    /**
     * 规则表缺失时的低分阈值兜底。
     */
    public static final BigDecimal LOW_SCORE_THRESHOLD = new BigDecimal("70.00");

    /**
     * 待维护分界：健康分低于 85 视为存在劣化趋势，需要安排维护。
     */
    public static final BigDecimal MAINTENANCE_THRESHOLD = new BigDecimal("85.00");

    public static final BigDecimal DEFAULT_BASE_YEARS = new BigDecimal("15.00");

    public static final BigDecimal DEFAULT_RUNTIME_WEIGHT = new BigDecimal("25.00");

    public static final BigDecimal DEFAULT_START_STOP_WEIGHT = new BigDecimal("25.00");

    public static final BigDecimal DEFAULT_EFFICIENCY_WEIGHT = new BigDecimal("30.00");

    public static final BigDecimal DEFAULT_VIBRATION_WEIGHT = new BigDecimal("20.00");

    /**
     * 详情页返回的历史评估条数。
     */
    public static final int HISTORY_LIMIT = 12;

    private HealthRuleDefaults() {
    }

    /**
     * 无历史评估时的额定效率：热泵为 COP，其余为 0-1 比值。
     */
    public static BigDecimal ratedEfficiency(HealthDeviceType type) {
        return switch (type) {
            case HEAT_PUMP -> new BigDecimal("4.60");
            case BOILER -> new BigDecimal("0.90");
            case CIRCULATOR -> new BigDecimal("0.82");
            case WASTE_HEAT -> new BigDecimal("0.80");
        };
    }

    /**
     * 无历史评估时的日均启停次数，用于按投运天数推算累计启停。
     */
    public static double dailyStartRate(HealthDeviceType type) {
        return switch (type) {
            case HEAT_PUMP -> 0.5;
            case BOILER -> 2.0;
            case CIRCULATOR -> 24.0;
            case WASTE_HEAT -> 1.0;
        };
    }

    /**
     * 无历史评估时的振动值：取参考值的 80%，视为正常磨损。
     */
    public static BigDecimal defaultVibration(HealthDeviceType type) {
        return type.getVibrationReference().multiply(new BigDecimal("0.80"))
                .setScale(4, java.math.RoundingMode.HALF_UP);
    }

    /**
     * 无历史评估时的电流负载百分比。
     */
    public static BigDecimal defaultCurrentPercent() {
        return new BigDecimal("85.00");
    }
}
