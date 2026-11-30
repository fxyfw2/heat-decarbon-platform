package com.lvbosen.thermal.module.monitor.overview.support;

import java.math.BigDecimal;
import java.time.Month;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 运行总览指标口径常量。
 *
 * <p>参数键与 {@code sys_param} 种子一一对应；缺失或非法时回退到与产品设计文档一致的默认值。
 * 标煤与碳排折算均先按千克计算，再除以 1000 转为 tce / tCO2。</p>
 */
public final class OverviewConstants {

    public static final String TYPE_HEAT_PUMP = "HEAT_PUMP";

    public static final String TYPE_CIRCULATOR = "CIRCULATOR";

    public static final String TYPE_BOILER = "BOILER";

    /**
     * 能效监测取数的关键机组；设备编码与种子台账一致。
     */
    public static final String DEVICE_HEAT_PUMP = "HP-001";

    public static final String DEVICE_BOILER = "EB-001";

    public static final String METRIC_SYSTEM_COP = "SYSTEM_COP";

    public static final String METRIC_HEAT_PUMP_COP = "HEAT_PUMP_COP";

    public static final String METRIC_BOILER_EFFICIENCY = "BOILER_EFFICIENCY";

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

    public static final String PARAM_SCOP_BASELINE = "efficiency.scop.baseline";

    /**
     * 天然气低位热值（GJ/m3）；默认值由 1.33 kgce/m3 × 29.3076 MJ/kgce 折算。
     */
    public static final String PARAM_GAS_HEAT = "gas.heat.value";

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

    public static final List<String> PARAM_KEYS = List.of(
            PARAM_HEAT_PRICE, PARAM_GAS_PRICE, PARAM_STEAM_PRICE,
            PARAM_GAS_FACTOR, PARAM_GRID_FACTOR,
            PARAM_COAL_ELECTRICITY, PARAM_COAL_GAS,
            PARAM_BOILER_WINTER, PARAM_BOILER_NONWINTER,
            PARAM_LOSS_BEFORE, PARAM_LOSS_AFTER,
            PARAM_SCOP_BASELINE, PARAM_GAS_HEAT);

    /**
     * 参数默认值，与《软件设计文档》的技术口径一致。
     */
    public static final Map<String, String> PARAM_DEFAULTS = Map.ofEntries(
            Map.entry(PARAM_HEAT_PRICE, "68.00"),
            Map.entry(PARAM_GAS_PRICE, "3.45"),
            Map.entry(PARAM_STEAM_PRICE, "260.00"),
            Map.entry(PARAM_GAS_FACTOR, "2.16"),
            Map.entry(PARAM_GRID_FACTOR, "0.5703"),
            Map.entry(PARAM_COAL_ELECTRICITY, "0.1229"),
            Map.entry(PARAM_COAL_GAS, "1.33"),
            Map.entry(PARAM_BOILER_WINTER, "78.00"),
            Map.entry(PARAM_BOILER_NONWINTER, "72.00"),
            Map.entry(PARAM_LOSS_BEFORE, "0.12"),
            Map.entry(PARAM_LOSS_AFTER, "0.07"),
            Map.entry(PARAM_SCOP_BASELINE, "0.78"),
            Map.entry(PARAM_GAS_HEAT, "0.03898"));

    private OverviewConstants() {
    }
}
