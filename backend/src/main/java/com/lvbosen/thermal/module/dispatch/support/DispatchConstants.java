package com.lvbosen.thermal.module.dispatch.support;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/**
 * 优化调度模块的固定口径与参数键。
 *
 * <p>负荷预测按 15 分钟粒度输出 96 点，历史窗口取 28 天；节费测算所需的蓄热容量、
 * 蓄放热效率、热泵估算 COP 与蒸汽焓值均读取 {@code sys_param}，缺省值只用于配置缺失时兜底。</p>
 */
public final class DispatchConstants {

    /**
     * 业务时区：今日预测、当前电价档位与定时任务统一按北京时间判定。
     */
    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    /**
     * 每日预测点数：24 小时 × 4 个 15 分钟时段。
     */
    public static final int SLOTS_PER_DAY = 96;

    public static final int SLOT_MINUTES = 15;

    /**
     * 预测模型回看窗口：最近 28 天，按星期对齐后每档位有 4 个样本。
     */
    public static final int HISTORY_DAYS = 28;

    public static final String SOURCE_MODEL = "MODEL";

    public static final String MODEL_VERSION = "RULE-28D-V1";

    /**
     * 蓄热水罐液位测点，作为蓄热 SOC（充热量百分比）的采集来源。
     */
    public static final String POINT_TANK_LEVEL = "LEVEL.TANK001.PCT";

    public static final String PARAM_STORAGE_CAPACITY = "dispatch.storage.capacity";

    public static final String PARAM_STORAGE_EFFICIENCY = "dispatch.storage.efficiency";

    public static final String PARAM_HEAT_PUMP_COP = "dispatch.heatpump.cop";

    public static final String PARAM_STEAM_ENTHALPY = "dispatch.steam.enthalpy";

    public static final List<String> PARAM_KEYS = List.of(
            PARAM_STORAGE_CAPACITY,
            PARAM_STORAGE_EFFICIENCY,
            PARAM_HEAT_PUMP_COP,
            PARAM_STEAM_ENTHALPY);

    public static final Map<String, String> PARAM_DEFAULTS = Map.of(
            PARAM_STORAGE_CAPACITY, "1200.00",
            PARAM_STORAGE_EFFICIENCY, "0.95",
            PARAM_HEAT_PUMP_COP, "4.20",
            PARAM_STEAM_ENTHALPY, "2.80");

    private DispatchConstants() {
    }
}
