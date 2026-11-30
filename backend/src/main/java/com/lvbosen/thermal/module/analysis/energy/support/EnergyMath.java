package com.lvbosen.thermal.module.analysis.energy.support;

import java.math.BigDecimal;

/**
 * 能耗数值工具：空值按 0 处理，避免聚合行出现 null 参与运算。
 */
public final class EnergyMath {

    private EnergyMath() {
    }

    public static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public static BigDecimal sum(BigDecimal... values) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal value : values) {
            total = total.add(nvl(value));
        }
        return total;
    }
}
