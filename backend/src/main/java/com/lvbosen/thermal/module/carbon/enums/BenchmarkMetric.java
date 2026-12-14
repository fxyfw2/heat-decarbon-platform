package com.lvbosen.thermal.module.carbon.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 行业基准指标编码，与 {@code cfg_industry_benchmark.metric_code} 的取值一一对应。
 *
 * <p>前三项为能效比值，用于 12 个月对标折线与雷达维度；{@code REDUCTION} 为年度减碳目标
 * （tCO2），雷达按 1/12 折算为月度目标，年度指标卡按全年目标计算完成率。</p>
 */
@Getter
@RequiredArgsConstructor
public enum BenchmarkMetric {

    SYSTEM_COP("SYSTEM_COP", "系统综合能效", "COP"),

    HEAT_PUMP_COP("HEAT_PUMP_COP", "热泵机组能效", "COP"),

    BOILER_EFFICIENCY("BOILER_EFFICIENCY", "电锅炉效率", "比值"),

    REDUCTION("REDUCTION", "月度减碳量", "tCO₂");

    private final String code;

    private final String label;

    private final String unit;
}
