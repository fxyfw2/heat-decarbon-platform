package com.lvbosen.thermal.module.dispatch.support;

import com.lvbosen.thermal.module.dispatch.dto.DispatchRunRow;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 负荷口径的公共换算，供预测生成与实测曲线共用。
 *
 * <p>热负荷 = 热泵供热量 +（G 区 + H 区蒸汽流量）× 蒸汽焓值；小时行按 3.6 GJ/MWh 折算为 MW，
 * 15 分钟时点的热量为 MW × 0.25 h × 3.6 GJ/MWh = MW × 0.9 GJ。</p>
 */
public final class DispatchLoadMath {

    private static final BigDecimal GJ_PER_MWH = new BigDecimal("3.6");

    private static final BigDecimal THOUSAND = new BigDecimal("1000");

    private static final BigDecimal SLOT_HOURS = new BigDecimal("0.25");

    private static final int CALC_SCALE = 10;

    private DispatchLoadMath() {
    }

    /**
     * 小时运行行折算为热量（GJ）：热泵供热量 +（G 区 + H 区蒸汽流量）× 蒸汽焓值。
     * <p>回看与预测共用该口径，避免同一份运行数据出现两套热量。</p>
     */
    public static BigDecimal hourlyHeatGj(DispatchRunRow row, BigDecimal steamEnthalpy) {
        BigDecimal steamT = DispatchMath.nvl(row.getGAreaFlowKg())
                .add(DispatchMath.nvl(row.getHAreaFlowKg()))
                .divide(THOUSAND, CALC_SCALE, RoundingMode.HALF_UP);
        return DispatchMath.nvl(row.getHeatSupplyGj()).add(steamT.multiply(steamEnthalpy));
    }

    /**
     * 小时运行行折算为平均热负荷（MW）。
     */
    public static BigDecimal hourlyLoadMw(DispatchRunRow row, BigDecimal steamEnthalpy) {
        return hourlyHeatGj(row, steamEnthalpy)
                .divide(GJ_PER_MWH, CALC_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 15 分钟时点的热量（GJ）。
     */
    public static BigDecimal slotHeatGj(BigDecimal loadMw) {
        return DispatchMath.nvl(loadMw).multiply(SLOT_HOURS).multiply(GJ_PER_MWH);
    }

    /**
     * 15 分钟时点的热量（MWh）。
     */
    public static BigDecimal slotHeatMwh(BigDecimal loadMw) {
        return DispatchMath.nvl(loadMw).multiply(SLOT_HOURS);
    }
}
