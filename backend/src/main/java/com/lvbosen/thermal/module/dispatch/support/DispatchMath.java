package com.lvbosen.thermal.module.dispatch.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 优化调度计算的小工具：空值归一、统一舍入与安全除法。
 */
public final class DispatchMath {

    private static final int CALC_SCALE = 10;

    private DispatchMath() {
    }

    public static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /**
     * 对外展示按指定小数位四舍五入；空值按 0 处理。
     */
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
