package com.lvbosen.thermal.module.dispatch.support;

import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;
import com.lvbosen.thermal.module.dispatch.entity.BizLoadForecast;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 预计节省电费的规则估算。
 *
 * <p>按“谷段蓄热、峰/尖时段放热”的日循环测算：可移峰热量取当日峰/尖时段热量与蓄热罐
 * 日循环上限（额定容量）的较小值，按热泵 COP 折算电量，再乘“峰段加权电价 − 谷段电价 ÷
 * 蓄放热效率”。估算不使用当前 SOC：满罐与空罐都可以在一天内完成一次蓄放热循环，
 * 用瞬时 SOC 限制会让同一份预测数据在一天内漂移，与“日调度收益”语义不符。</p>
 */
@Slf4j
public final class SavingEstimator {

    private static final BigDecimal THOUSAND = new BigDecimal("1000");

    private static final BigDecimal GJ_PER_MWH = new BigDecimal("3.6");

    private SavingEstimator() {
    }

    /**
     * 估算日节费；参数非法或价差为负时返回 0。
     */
    public static BigDecimal estimate(List<BizLoadForecast> forecast, ElectricityPriceVO price,
                                      Map<String, BigDecimal> params) {
        BigDecimal capacity = params.get(DispatchConstants.PARAM_STORAGE_CAPACITY);
        BigDecimal efficiency = params.get(DispatchConstants.PARAM_STORAGE_EFFICIENCY);
        BigDecimal cop = params.get(DispatchConstants.PARAM_HEAT_PUMP_COP);
        if (capacity == null || efficiency == null || cop == null
                || capacity.signum() <= 0 || efficiency.signum() <= 0 || cop.signum() <= 0) {
            log.warn("优化调度参数非法，预计节省电费按 0 计：capacity={}, efficiency={}, cop={}",
                    capacity, efficiency, cop);
            return DispatchMath.display(BigDecimal.ZERO, 2);
        }

        BigDecimal highHeatGj = BigDecimal.ZERO;
        BigDecimal highCost = BigDecimal.ZERO;
        for (BizLoadForecast point : forecast) {
            PriceTier tier = PriceTier.of(point.getForecastTime().toLocalTime());
            if (!tier.isHighPrice()) {
                continue;
            }
            BigDecimal heatGj = DispatchLoadMath.slotHeatGj(point.getLoadMw());
            highHeatGj = highHeatGj.add(heatGj);
            highCost = highCost.add(heatGj.multiply(DispatchPrices.of(tier, price)));
        }
        if (highHeatGj.signum() <= 0) {
            return DispatchMath.display(BigDecimal.ZERO, 2);
        }

        BigDecimal shiftHeatGj = highHeatGj.min(capacity);
        BigDecimal weightedHighPrice = DispatchMath.divide(highCost, highHeatGj);
        BigDecimal valleyCost = DispatchMath.divide(price.getValleyPrice(), efficiency);
        BigDecimal spread = weightedHighPrice.subtract(valleyCost);
        if (spread.signum() <= 0) {
            return DispatchMath.display(BigDecimal.ZERO, 2);
        }

        BigDecimal electricityKwh = DispatchMath.divide(
                DispatchMath.divide(shiftHeatGj.multiply(THOUSAND), GJ_PER_MWH), cop);
        return DispatchMath.display(electricityKwh.multiply(spread), 2);
    }
}
