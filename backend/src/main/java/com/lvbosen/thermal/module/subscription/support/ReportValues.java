package com.lvbosen.thermal.module.subscription.support;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 报表数值格式化：空值统一显示为“—”，避免邮件正文出现 null。
 */
public final class ReportValues {

    private static final String EMPTY = "—";

    private ReportValues() {
    }

    public static String number(BigDecimal value, int scale) {
        return value == null ? EMPTY : value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

    public static String number(BigDecimal value, int scale, String unit) {
        return value == null ? EMPTY : number(value, scale) + " " + unit;
    }

    public static String percent(BigDecimal value, int scale) {
        return value == null ? EMPTY : number(value, scale) + "%";
    }

    public static String text(String value) {
        return value == null || value.isBlank() ? EMPTY : value.trim();
    }
}
