package com.lvbosen.thermal.module.dispatch.support;

import java.math.BigDecimal;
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
     * 每日小时行数：T+1 回看要求 {@code stat_run_data} 的 HOUR 粒度行完整。
     */
    public static final int HOURS_PER_DAY = 24;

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

    /**
     * 电锅炉电热效率，用于“热泵优先”替代电锅炉的电量差收益估算。
     */
    public static final String PARAM_BOILER_EFFICIENCY = "dispatch.boiler.efficiency";

    /**
     * T+1 回看可信阈值：覆盖“回看偏差率阈值”参数，绝对偏差不超过该值判定模型可信。
     */
    public static final String PARAM_REVIEW_THRESHOLD = "forecast.deviation.threshold";

    /**
     * T+1 回看默认阈值（10%）：参数缺失、非法或配置为负数时回退该值。
     */
    public static final BigDecimal DEFAULT_REVIEW_THRESHOLD = new BigDecimal("0.10");

    public static final List<String> PARAM_KEYS = List.of(
            PARAM_STORAGE_CAPACITY,
            PARAM_STORAGE_EFFICIENCY,
            PARAM_HEAT_PUMP_COP,
            PARAM_STEAM_ENTHALPY,
            PARAM_BOILER_EFFICIENCY,
            PARAM_REVIEW_THRESHOLD);

    public static final Map<String, String> PARAM_DEFAULTS = Map.of(
            PARAM_STORAGE_CAPACITY, "1200.00",
            PARAM_STORAGE_EFFICIENCY, "0.95",
            PARAM_HEAT_PUMP_COP, "4.20",
            PARAM_STEAM_ENTHALPY, "2.80",
            PARAM_BOILER_EFFICIENCY, "0.95",
            PARAM_REVIEW_THRESHOLD, DEFAULT_REVIEW_THRESHOLD.toPlainString());

    /**
     * 设备类型编码，用于读取热泵、电锅炉与余热回收的额定参数。
     */
    public static final String TYPE_HEAT_PUMP = "HEAT_PUMP";

    public static final String TYPE_BOILER = "BOILER";

    public static final String TYPE_WASTE_HEAT = "WASTE_HEAT";

    /**
     * 电锅炉辅机设备编码，停运收益按辅机额定功率估算。
     */
    public static final String DEVICE_BOILER_AUX = "EB-001-AUX";

    /**
     * 回看存疑上限相对可信阈值的倍数：绝对偏差超过 2 倍阈值判定模型不可信。
     */
    public static final int REVIEW_DOUBTFUL_FACTOR = 2;

    /**
     * 设备台账缺失时的额定参数兜底值，与种子数据一致。
     */
    public static final String DEFAULT_HEAT_PUMP_CAPACITY_KW = "3200";

    public static final String DEFAULT_WASTE_HEAT_CAPACITY_KW = "800";

    public static final String DEFAULT_BOILER_AUX_POWER_KW = "160";

    public static final String DEFAULT_BOILER_CAPACITY_TPH = "8";

    private DispatchConstants() {
    }
}
