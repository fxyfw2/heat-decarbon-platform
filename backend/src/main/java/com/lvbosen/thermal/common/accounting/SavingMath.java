package com.lvbosen.thermal.common.accounting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * 核算公共小工具：空值归一、统一舍入与安全除法。
 */
public final class SavingMath {

    private static final int CALC_SCALE = 10;

    private SavingMath() {
    }

    public static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /**
     * 指标展示统一保留 4 位小数，四舍五入。
     */
    public static BigDecimal display(BigDecimal value) {
        return display(value, 4);
    }

    public static BigDecimal display(BigDecimal value, int scale) {
        return nvl(value).setScale(scale, RoundingMode.HALF_UP);
    }

    /**
     * 分母为 0 时返回 0，避免空区间产生异常或 Infinity。
     */
    public static BigDecimal divide(BigDecimal dividend, BigDecimal divisor) {
        if (divisor == null || divisor.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return nvl(dividend).divide(divisor, CALC_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 取核算参数值，缺失时回退到设计文档默认值。
     */
    public static BigDecimal param(Map<String, BigDecimal> params, String key) {
        BigDecimal value = params == null ? null : params.get(key);
        return value == null ? SavingConstants.NUMERIC_DEFAULTS.get(key) : value;
    }
}
