package com.lvbosen.thermal.common.accounting;

import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 节能收益核算的公共口径。
 *
 * <p>运行总览与结算试算共用同一套公式与参数键，避免同一区间在两个页面算出不同金额
 * （ADR-0005、ADR-0008）。参数键与 {@code sys_param} 种子一一对应，缺失或非法时回退到
 * 《软件设计文档》的默认值。标煤与碳排先按千克计算，再除以 1000 转为 tce / tCO2。</p>
 */
public final class SavingConstants {

    public static final String TYPE_HEAT_PUMP = "HEAT_PUMP";

    public static final String TYPE_CIRCULATOR = "CIRCULATOR";

    public static final String TYPE_BOILER = "BOILER";

    public static final String PARAM_HEAT_PRICE = "price.heat";

    public static final String PARAM_GAS_PRICE = "price.gas";

    public static final String PARAM_STEAM_PRICE = "price.steam";

    public static final String PARAM_GAS_FACTOR = "carbon.factor.gas";

    public static final String PARAM_GRID_FACTOR = "carbon.factor.grid";

    public static final String PARAM_COAL_ELECTRICITY = "coal.factor.electricity";

    public static final String PARAM_COAL_GAS = "coal.factor.gas";

    public static final String PARAM_BOILER_WINTER = "boiler.gas.coefficient.winter";

    public static final String PARAM_BOILER_NONWINTER = "boiler.gas.coefficient.nonwinter";

    public static final String PARAM_LOSS_BEFORE = "pipe.loss.before";

    public static final String PARAM_LOSS_AFTER = "pipe.loss.after";

    /**
     * 天然气低位热值（GJ/m3）；默认值由 1.33 kgce/m3 × 29.3076 MJ/kgce 折算。
     */
    public static final String PARAM_GAS_HEAT = "gas.heat.value";

    /**
     * 运行总览与计算器需要的数值参数；项目名与分成比例属于结算领域，见
     * {@code SettlementConstants}。
     */
    public static final List<String> ACCOUNTING_PARAM_KEYS = List.of(
            PARAM_HEAT_PRICE, PARAM_GAS_PRICE, PARAM_STEAM_PRICE,
            PARAM_GAS_FACTOR, PARAM_GRID_FACTOR,
            PARAM_COAL_ELECTRICITY, PARAM_COAL_GAS,
            PARAM_BOILER_WINTER, PARAM_BOILER_NONWINTER,
            PARAM_LOSS_BEFORE, PARAM_LOSS_AFTER,
            PARAM_GAS_HEAT);

    /**
     * 数值参数默认值，与《软件设计文档》及 {@code db/data.sql} 一致。
     */
    public static final Map<String, BigDecimal> NUMERIC_DEFAULTS = Map.ofEntries(
            Map.entry(PARAM_HEAT_PRICE, new BigDecimal("68.00")),
            Map.entry(PARAM_GAS_PRICE, new BigDecimal("3.45")),
            Map.entry(PARAM_STEAM_PRICE, new BigDecimal("260.00")),
            Map.entry(PARAM_GAS_FACTOR, new BigDecimal("2.16")),
            Map.entry(PARAM_GRID_FACTOR, new BigDecimal("0.5703")),
            Map.entry(PARAM_COAL_ELECTRICITY, new BigDecimal("0.1229")),
            Map.entry(PARAM_COAL_GAS, new BigDecimal("1.33")),
            Map.entry(PARAM_BOILER_WINTER, new BigDecimal("78.00")),
            Map.entry(PARAM_BOILER_NONWINTER, new BigDecimal("72.00")),
            Map.entry(PARAM_LOSS_BEFORE, new BigDecimal("0.12")),
            Map.entry(PARAM_LOSS_AFTER, new BigDecimal("0.07")),
            Map.entry(PARAM_GAS_HEAT, new BigDecimal("0.03898")));

    /**
     * 1 千瓦时折算为 GJ。
     */
    public static final BigDecimal KWH_GJ = new BigDecimal("0.0036");

    public static final BigDecimal THOUSAND = new BigDecimal("1000");

    public static final BigDecimal TEN_THOUSAND = new BigDecimal("10000");

    /**
     * 冬季口径：11 月至次年 3 月，电锅炉产汽按冬季折算系数计算。
     */
    public static final Set<Month> WINTER_MONTHS = EnumSet.of(
            Month.NOVEMBER, Month.DECEMBER, Month.JANUARY, Month.FEBRUARY, Month.MARCH);

    private SavingConstants() {
    }
}
