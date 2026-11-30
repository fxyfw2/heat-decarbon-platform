package com.lvbosen.thermal.module.monitor.overview.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 总览指标计算的小工具：空值归一、统一舍入与安全除法。
 */
public final class OverviewMath {

    private static final int CALC_SCALE = 10;

    private OverviewMath() {
    }

    public static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /**
     * 对外展示统一保留 4 位小数，四舍五入。
     */
    public static BigDecimal display(BigDecimal value) {
        return nvl(value).setScale(4, RoundingMode.HALF_UP);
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
}
