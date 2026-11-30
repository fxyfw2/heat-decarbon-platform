package com.lvbosen.thermal.module.monitor.overview.support;

import com.lvbosen.thermal.common.accounting.SavingConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 运行总览特有的口径常量。
 *
 * <p>三系统核算的参数键、默认值与公式已抽到 {@link SavingConstants}，与结算试算共用；
 * 本类只保留能效对照与设备健康相关的常量。</p>
 */
public final class OverviewConstants {

    /**
     * 能效监测取数的关键机组；设备编码与种子台账一致。
     */
    public static final String DEVICE_HEAT_PUMP = "HP-001";

    public static final String DEVICE_BOILER = "EB-001";

    public static final String METRIC_SYSTEM_COP = "SYSTEM_COP";

    public static final String METRIC_HEAT_PUMP_COP = "HEAT_PUMP_COP";

    public static final String METRIC_BOILER_EFFICIENCY = "BOILER_EFFICIENCY";

    public static final String PARAM_SCOP_BASELINE = "efficiency.scop.baseline";

    public static final BigDecimal DEFAULT_SCOP_BASELINE = new BigDecimal("0.78");

    /**
     * 总览一次加载的参数键：核算参数 + SCOP 改造前基准。
     */
    public static final List<String> PARAM_KEYS = buildParamKeys();

    private OverviewConstants() {
    }

    private static List<String> buildParamKeys() {
        List<String> keys = new ArrayList<>(SavingConstants.ACCOUNTING_PARAM_KEYS);
        keys.add(PARAM_SCOP_BASELINE);
        return List.copyOf(keys);
    }
}
