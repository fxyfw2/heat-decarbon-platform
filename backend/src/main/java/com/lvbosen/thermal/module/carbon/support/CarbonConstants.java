package com.lvbosen.thermal.module.carbon.support;

import java.math.BigDecimal;

/**
 * 能效碳排的固定口径与默认值。
 *
 * <p>排放因子、燃气热值与电锅炉折算系数复用 {@code common.accounting} 的参数键，不另建一套；
 * 本类只保留碳排页独有的参数与展示常量。</p>
 */
public final class CarbonConstants {

    /**
     * 余热回收贡献占比：无余热热量表，按月度供热量 × 占比估算（ADR-0014）。
     */
    public static final String PARAM_WASTE_HEAT_RATIO = "waste.heat.ratio";

    public static final BigDecimal DEFAULT_WASTE_HEAT_RATIO = new BigDecimal("0.30");

    /**
     * 年度指标卡与雷达图的月份数。
     */
    public static final BigDecimal MONTHS_PER_YEAR = new BigDecimal("12");

    public static final int MONTHS_IN_YEAR = 12;

    public static final BigDecimal HUNDRED = new BigDecimal("100");

    private CarbonConstants() {
    }
}
