package com.lvbosen.thermal.module.dispatch.support;

import com.lvbosen.thermal.module.config.boiler.vo.BoilerPeriodVO;
import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;
import com.lvbosen.thermal.module.dispatch.entity.BizLoadForecast;
import com.lvbosen.thermal.module.dispatch.enums.DispatchStrategyType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 调度策略规则生成器。
 *
 * <p>以 ADR-0003 的固定分时时段为价格信号，按时段窗口生成六类策略：
 * 谷段蓄热（23:00-08:00）、峰段放热（17:00-21:00）、热泵优先（11:00-15:00）、
 * 余热回收最大化（06:00-08:00）、联合运行（22:00-23:00）与电锅炉停运。
 * 电锅炉停运窗口取“高价时段 ∩ 电锅炉允许运行时段”，因此禁运时段内不会出现
 * 任何电锅炉启停或包含电锅炉的联合运行策略。</p>
 *
 * <p>预计收益按各策略自身机制独立估算，不保证互不重叠，也不等于指标卡“预计节省电费”；
 * 热泵优先与电锅炉停运按同一窗口的主、辅电耗拆分，不重复计算；口径详见 ADR-0007。
 * 所有窗口按 15 分钟时点取样，与负荷预测粒度一致。</p>
 */
public final class StrategyGenerator {

    private static final int MINUTES_PER_DAY = 24 * 60;

    private static final int SLOTS_PER_DAY = DispatchConstants.SLOTS_PER_DAY;

    /**
     * 每 GJ 热量对应的电量（kWh）：1000 MJ ÷ 3.6 MJ/kWh。
     */
    private static final BigDecimal KWH_PER_GJ = new BigDecimal("277.7778");

    private static final BigDecimal MINUTES_PER_HOUR = new BigDecimal("60");

    private static final BigDecimal THOUSAND = new BigDecimal("1000");

    private static final BigDecimal GJ_PER_MWH = new BigDecimal("3.6");

    private static final int CALC_SCALE = 10;

    // 固定策略窗口（分钟），与 ADR-0003 的固定分时时段对齐。
    // 谷段蓄热跨越零点：23:00-24:00 与次日 00:00-08:00 合并为 23:00-08:00。
    private static final int VALLEY_START = 23 * 60;

    private static final int VALLEY_END = 8 * 60;

    private static final int PEAK_RELEASE_START = 17 * 60;

    private static final int PEAK_RELEASE_END = 21 * 60;

    private static final int HEAT_PUMP_FIRST_START = 11 * 60;

    private static final int HEAT_PUMP_FIRST_END = 15 * 60;

    private static final int WASTE_HEAT_START = 6 * 60;

    private static final int WASTE_HEAT_END = 8 * 60;

    // 联合运行取 22:00-23:00：电锅炉从 22:00 起允许运行，且该小时属平段（21:00-23:00），
    // 作为峰前预蓄热窗口；23:00 后进入谷段，归谷段蓄热策略。
    private static final int JOINT_OPERATION_START = 22 * 60;

    private static final int JOINT_OPERATION_END = 23 * 60;

    private StrategyGenerator() {
    }

    /**
     * 设备额定参数，用于把策略收益约束在设备能力范围内。
     *
     * @param heatPumpKw    热泵额定容量（kW）
     * @param wasteHeatKw   余热回收机组额定功率（kW）
     * @param boilerAuxKw   电锅炉辅机额定功率（kW）
     * @param boilerTph     电锅炉额定产汽量（t/h）
     */
    public record DeviceCapacity(BigDecimal heatPumpKw, BigDecimal wasteHeatKw,
                                 BigDecimal boilerAuxKw, BigDecimal boilerTph) {
    }

    /**
     * 生成后的策略计划，由服务层落库并补充状态与排序。
     */
    public record StrategyPlan(DispatchStrategyType type, LocalTime start, LocalTime end,
                               String deviceTags, BigDecimal benefit, String remark) {
    }

    /**
     * 按预测、电价、参数、电锅炉时段与设备能力生成当日策略。
     *
     * <p>无预测或无生效电价时返回空列表；策略生成不读取蓄热瞬时 SOC，
     * 因为一天内可以完成一次完整蓄放热循环，容量约束已由蓄热额定容量表达。</p>
     */
    public static List<StrategyPlan> generate(List<BizLoadForecast> forecast, ElectricityPriceVO price,
                                              Map<String, BigDecimal> params,
                                              List<BoilerPeriodVO> boilerPeriods,
                                              DeviceCapacity capacity) {
        if (forecast == null || forecast.isEmpty() || price == null) {
            return List.of();
        }
        BigDecimal cop = params.get(DispatchConstants.PARAM_HEAT_PUMP_COP);
        BigDecimal storageCapacity = params.get(DispatchConstants.PARAM_STORAGE_CAPACITY);
        BigDecimal boilerEfficiency = params.get(DispatchConstants.PARAM_BOILER_EFFICIENCY);
        BigDecimal steamEnthalpy = params.get(DispatchConstants.PARAM_STEAM_ENTHALPY);
        if (cop == null || cop.signum() <= 0 || storageCapacity == null || storageCapacity.signum() <= 0
                || boilerEfficiency == null || boilerEfficiency.signum() <= 0
                || steamEnthalpy == null || steamEnthalpy.signum() <= 0) {
            return List.of();
        }
        DeviceCapacity effectiveCapacity = capacity == null
                ? new DeviceCapacity(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
                : capacity;

        List<int[]> allowed = runningWindows(boilerPeriods);
        List<StrategyPlan> plans = new ArrayList<>(6);

        BigDecimal valleyHeat = windowHeatGj(forecast, VALLEY_START, VALLEY_END).min(storageCapacity);
        plans.add(valleyStorage(price, cop, valleyHeat, storageCapacity, allowed));
        plans.add(peakRelease(forecast, price, cop, storageCapacity, valleyHeat));
        plans.add(heatPumpFirst(forecast, price, cop, boilerEfficiency,
                effectiveCapacity.heatPumpKw(), allowed));
        for (int[] window : boilerStopWindows(allowed)) {
            plans.add(boilerStop(price, effectiveCapacity.boilerAuxKw(), window[0], window[1]));
        }
        plans.add(wasteHeatMax(forecast, price, cop, effectiveCapacity.wasteHeatKw()));
        if (isCovered(allowed, JOINT_OPERATION_START, JOINT_OPERATION_END)) {
            plans.add(jointOperation(forecast, price, boilerEfficiency, steamEnthalpy,
                    effectiveCapacity.boilerTph()));
        }
        return plans;
    }

    /**
     * 谷段蓄热：谷/深谷时段把热量存入蓄热罐，收益取“平价 − 谷价”的充电侧套利。
     *
     * <p>蓄热量由调用方按同一窗口先算出，既作为本策略的收益基数，也作为峰段放热的能量上限，
     * 避免出现“放大于蓄”的策略组合。</p>
     */
    private static StrategyPlan valleyStorage(ElectricityPriceVO price, BigDecimal cop,
                                              BigDecimal heat, BigDecimal storageCapacity,
                                              List<int[]> allowed) {
        BigDecimal spread = positive(DispatchMath.nvl(price.getFlatPrice())
                .subtract(DispatchMath.nvl(price.getValleyPrice())));
        BigDecimal benefit = DispatchMath.divide(heat.multiply(spread).multiply(KWH_PER_GJ), cop);
        boolean boilerAllowed = isCovered(allowed, VALLEY_START, VALLEY_END);
        String devices = boilerAllowed
                ? DispatchStrategyType.VALLEY_STORAGE.getDeviceTags()
                : "高温热泵机组,蓄热水罐";
        String remark = "谷/深谷时段蓄热，蓄热量取容量 " + strip(storageCapacity)
                + " GJ 与谷段热量的较小值；电锅炉标签"
                + (boilerAllowed ? "位于允许运行时段内" : "已按禁运约束剔除");
        return new StrategyPlan(DispatchStrategyType.VALLEY_STORAGE, minutesToTime(VALLEY_START),
                minutesToTime(VALLEY_END), devices, DispatchMath.display(benefit, 2), remark);
    }

    /**
     * 峰段放热：尖/峰时段以蓄热放热替代热泵电耗，收益取“高价 − 平价”的放电侧套利。
     *
     * <p>放热量同时受蓄热额定容量与当日谷段蓄热量约束，保证一天内蓄放热能量闭合
     * （不计散热损失），与规格“蓄热罐 SOC 0–100%”的约束方向一致。</p>
     */
    private static StrategyPlan peakRelease(List<BizLoadForecast> forecast, ElectricityPriceVO price,
                                            BigDecimal cop, BigDecimal storageCapacity,
                                            BigDecimal chargeHeat) {
        BigDecimal heat = windowHeatGj(forecast, PEAK_RELEASE_START, PEAK_RELEASE_END)
                .min(storageCapacity)
                .min(chargeHeat);
        BigDecimal spread = positive(weightedPrice(price, PEAK_RELEASE_START, PEAK_RELEASE_END)
                .subtract(DispatchMath.nvl(price.getFlatPrice())));
        BigDecimal benefit = DispatchMath.divide(heat.multiply(spread).multiply(KWH_PER_GJ), cop);
        String remark = "尖/峰时段放热，放热量取容量 " + strip(storageCapacity)
                + " GJ、谷段蓄热量 " + strip(chargeHeat) + " GJ 与高价时段热量的较小值";
        return new StrategyPlan(DispatchStrategyType.PEAK_RELEASE, minutesToTime(PEAK_RELEASE_START),
                minutesToTime(PEAK_RELEASE_END), DispatchStrategyType.PEAK_RELEASE.getDeviceTags(),
                DispatchMath.display(benefit, 2), remark);
    }

    /**
     * 热泵优先：峰段热泵按额定容量优先承担负荷，替代电锅炉，收益为两种热源的单位电量差。
     *
     * <p>收益只统计窗口内电锅炉允许运行的子区间：禁运时段锅炉本就不能启动，
     * 不存在“替代电锅炉”的增量收益；策略卡片时段仍保留完整峰段窗口，作为运行指令。</p>
     */
    private static StrategyPlan heatPumpFirst(List<BizLoadForecast> forecast, ElectricityPriceVO price,
                                              BigDecimal cop, BigDecimal boilerEfficiency,
                                              BigDecimal heatPumpKw, List<int[]> allowed) {
        BigDecimal efficiencyGap = positive(DispatchMath.divide(BigDecimal.ONE, boilerEfficiency)
                .subtract(DispatchMath.divide(BigDecimal.ONE, cop)));
        List<int[]> windows = intersect(
                List.of(new int[]{HEAT_PUMP_FIRST_START, HEAT_PUMP_FIRST_END}), allowed);
        BigDecimal heat = BigDecimal.ZERO;
        BigDecimal benefit = BigDecimal.ZERO;
        for (int[] window : windows) {
            BigDecimal capacityGj = DispatchMath.divide(
                    heatPumpKw.multiply(hoursOf(window[0], window[1])).multiply(GJ_PER_MWH),
                    THOUSAND);
            BigDecimal windowHeat = windowHeatGj(forecast, window[0], window[1]).min(capacityGj);
            heat = heat.add(windowHeat);
            benefit = benefit.add(windowHeat
                    .multiply(weightedPrice(price, window[0], window[1]))
                    .multiply(KWH_PER_GJ)
                    .multiply(efficiencyGap));
        }
        String remark = "峰段热泵按额定容量 " + strip(heatPumpKw) + " kW 优先承担负荷，替代电锅炉电量";
        remark += windows.isEmpty()
                ? "；窗口内电锅炉均处禁运时段，不计替代收益"
                : "；仅统计与允许运行时段重叠的 " + DispatchMath.display(heat, 2) + " GJ";
        return new StrategyPlan(DispatchStrategyType.HEAT_PUMP_FIRST,
                minutesToTime(HEAT_PUMP_FIRST_START), minutesToTime(HEAT_PUMP_FIRST_END),
                DispatchStrategyType.HEAT_PUMP_FIRST.getDeviceTags(),
                DispatchMath.display(benefit, 2), remark);
    }

    /**
     * 电锅炉停运：在允许运行时段内的高价窗口停运锅炉，收益按辅机额定功率与电价估算。
     *
     * <p>锅炉主热源被热泵替代的电量差已计入“热泵优先”，这里只计停运辅机自身电耗，
     * 两项相加才是停运窗口的完整节省，避免同一度电被两张卡片重复计入。</p>
     */
    private static StrategyPlan boilerStop(ElectricityPriceVO price, BigDecimal auxKw,
                                           int start, int end) {
        BigDecimal benefit = auxKw.multiply(hoursOf(start, end)).multiply(weightedPrice(price, start, end));
        String remark = "位于电锅炉允许运行时段内的高价窗口，停运辅机 " + strip(auxKw) + " kW";
        return new StrategyPlan(DispatchStrategyType.BOILER_STOP, minutesToTime(start),
                minutesToTime(end), DispatchStrategyType.BOILER_STOP.getDeviceTags(),
                DispatchMath.display(benefit, 2), remark);
    }

    /**
     * 余热回收最大化：早晨时段回收余热，收益按回收热量替代热泵电耗估算。
     *
     * <p>回收窗口 06:00-08:00 属谷段，电量按窗口加权电价计价，不能用平价高估收益。</p>
     */
    private static StrategyPlan wasteHeatMax(List<BizLoadForecast> forecast, ElectricityPriceVO price,
                                             BigDecimal cop, BigDecimal wasteHeatKw) {
        BigDecimal recoveredCapacityGj = DispatchMath.divide(
                wasteHeatKw.multiply(hoursOf(WASTE_HEAT_START, WASTE_HEAT_END)).multiply(GJ_PER_MWH),
                THOUSAND);
        BigDecimal heat = windowHeatGj(forecast, WASTE_HEAT_START, WASTE_HEAT_END)
                .min(recoveredCapacityGj);
        BigDecimal benefit = DispatchMath.divide(
                heat.multiply(weightedPrice(price, WASTE_HEAT_START, WASTE_HEAT_END)).multiply(KWH_PER_GJ),
                cop);
        String remark = "余热回收最大化，回收热量受机组额定功率 " + strip(wasteHeatKw) + " kW 约束";
        return new StrategyPlan(DispatchStrategyType.WASTE_HEAT_MAX, minutesToTime(WASTE_HEAT_START),
                minutesToTime(WASTE_HEAT_END), DispatchStrategyType.WASTE_HEAT_MAX.getDeviceTags(),
                DispatchMath.display(benefit, 2), remark);
    }

    /**
     * 联合运行：电锅炉允许运行的平价时段（22:00-23:00）由蓄热罐、锅炉与热泵协同预蓄热，
     * 收益按锅炉产热从峰段移至平价的价差估算，避免把平价时段误当作谷价时段。
     */
    private static StrategyPlan jointOperation(List<BizLoadForecast> forecast, ElectricityPriceVO price,
                                               BigDecimal boilerEfficiency, BigDecimal steamEnthalpy,
                                               BigDecimal boilerTph) {
        BigDecimal capacityGj = boilerTph.multiply(steamEnthalpy)
                .multiply(hoursOf(JOINT_OPERATION_START, JOINT_OPERATION_END));
        BigDecimal heat = windowHeatGj(forecast, JOINT_OPERATION_START, JOINT_OPERATION_END)
                .min(capacityGj);
        BigDecimal spread = positive(weightedPrice(price, PEAK_RELEASE_START, PEAK_RELEASE_END)
                .subtract(DispatchMath.nvl(price.getFlatPrice())));
        BigDecimal benefit = DispatchMath.divide(
                heat.multiply(spread).multiply(KWH_PER_GJ), boilerEfficiency);
        String remark = "平价时段联合预蓄热，替代峰段锅炉产热，产汽量受额定 "
                + strip(boilerTph) + " t/h 约束";
        return new StrategyPlan(DispatchStrategyType.JOINT_OPERATION,
                minutesToTime(JOINT_OPERATION_START), minutesToTime(JOINT_OPERATION_END),
                DispatchStrategyType.JOINT_OPERATION.getDeviceTags(),
                DispatchMath.display(benefit, 2), remark);
    }

    /**
     * 电锅炉停运窗口 = 高价时段 ∩ 允许运行时段，仅保留不少于一个 15 分钟时点的交集。
     */
    private static List<int[]> boilerStopWindows(List<int[]> allowed) {
        List<int[]> highBlocks = merge(highPriceRanges());
        List<int[]> intersections = intersect(highBlocks, allowed);
        List<int[]> windows = new ArrayList<>(intersections.size());
        for (int[] window : intersections) {
            if (window[1] - window[0] >= DispatchConstants.SLOT_MINUTES) {
                windows.add(window);
            }
        }
        return windows;
    }

    private static List<int[]> highPriceRanges() {
        List<int[]> ranges = new ArrayList<>();
        for (PriceTier tier : List.of(PriceTier.PEAK, PriceTier.SHARP)) {
            for (int[] range : tier.getMinuteRanges()) {
                ranges.add(range);
            }
        }
        return ranges;
    }

    /**
     * 把电锅炉时段转换为“允许运行”的分钟区间；跨零点拆成两段并合并相邻区间。
     */
    private static List<int[]> runningWindows(List<BoilerPeriodVO> periods) {
        List<int[]> windows = new ArrayList<>();
        if (periods == null) {
            return windows;
        }
        for (BoilerPeriodVO period : periods) {
            if (!Boolean.TRUE.equals(period.getRunning())
                    || period.getStartTime() == null || period.getEndTime() == null) {
                continue;
            }
            int start = toMinutes(period.getStartTime());
            int end = toMinutes(period.getEndTime());
            if (start == end) {
                continue;
            }
            if (start < end) {
                windows.add(new int[]{start, end});
            } else {
                windows.add(new int[]{start, MINUTES_PER_DAY});
                windows.add(new int[]{0, end});
            }
        }
        return merge(windows);
    }

    /**
     * 判断窗口是否被允许运行时段完整覆盖；跨零点窗口拆成两段分别判断。
     */
    private static boolean isCovered(List<int[]> allowed, int start, int end) {
        if (start == end) {
            return false;
        }
        if (start < end) {
            return isRangeCovered(allowed, start, end);
        }
        return isRangeCovered(allowed, start, MINUTES_PER_DAY) && isRangeCovered(allowed, 0, end);
    }

    private static boolean isRangeCovered(List<int[]> allowed, int start, int end) {
        int cursor = start;
        for (int[] window : allowed) {
            if (window[1] <= cursor) {
                continue;
            }
            if (window[0] > cursor) {
                return false;
            }
            cursor = Math.max(cursor, window[1]);
            if (cursor >= end) {
                return true;
            }
        }
        return cursor >= end;
    }

    /**
     * 合并重叠或首尾相接的区间，输入按开始分钟升序处理。
     */
    private static List<int[]> merge(List<int[]> ranges) {
        List<int[]> sorted = new ArrayList<>(ranges);
        sorted.sort(Comparator.comparingInt(range -> range[0]));
        List<int[]> merged = new ArrayList<>(sorted.size());
        for (int[] range : sorted) {
            if (range[1] <= range[0]) {
                continue;
            }
            if (merged.isEmpty() || range[0] > merged.get(merged.size() - 1)[1]) {
                merged.add(new int[]{range[0], range[1]});
            } else {
                int[] last = merged.get(merged.size() - 1);
                last[1] = Math.max(last[1], range[1]);
            }
        }
        return merged;
    }

    /**
     * 求两个已合并区间集合的交集。
     */
    private static List<int[]> intersect(List<int[]> first, List<int[]> second) {
        List<int[]> intersections = new ArrayList<>();
        int i = 0;
        int j = 0;
        while (i < first.size() && j < second.size()) {
            int start = Math.max(first.get(i)[0], second.get(j)[0]);
            int end = Math.min(first.get(i)[1], second.get(j)[1]);
            if (end > start) {
                intersections.add(new int[]{start, end});
            }
            if (first.get(i)[1] < second.get(j)[1]) {
                i++;
            } else {
                j++;
            }
        }
        return intersections;
    }

    /**
     * 汇总窗口内的预测热量（GJ），窗口左闭右开，支持跨零点。
     */
    private static BigDecimal windowHeatGj(List<BizLoadForecast> forecast, int start, int end) {
        BigDecimal total = BigDecimal.ZERO;
        for (BizLoadForecast point : forecast) {
            if (point.getForecastTime() == null || point.getLoadMw() == null) {
                continue;
            }
            if (inWindow(toMinutes(point.getForecastTime().toLocalTime()), start, end)) {
                total = total.add(DispatchLoadMath.slotHeatGj(point.getLoadMw()));
            }
        }
        return total;
    }

    /**
     * 按 15 分钟时点计算窗口加权电价；窗口按左闭右开处理，支持跨零点。
     */
    private static BigDecimal weightedPrice(ElectricityPriceVO price, int start, int end) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (int slot = 0; slot < SLOTS_PER_DAY; slot++) {
            int minute = slot * DispatchConstants.SLOT_MINUTES;
            if (inWindow(minute, start, end)) {
                sum = sum.add(DispatchPrices.of(PriceTier.of(minutesToTime(minute)), price));
                count++;
            }
        }
        return count == 0 ? BigDecimal.ZERO
                : sum.divide(BigDecimal.valueOf(count), CALC_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal hoursOf(int start, int end) {
        if (start == end) {
            return BigDecimal.ZERO;
        }
        int minutes = start < end ? end - start : (MINUTES_PER_DAY - start) + end;
        return BigDecimal.valueOf(minutes).divide(MINUTES_PER_HOUR, CALC_SCALE, RoundingMode.HALF_UP);
    }

    private static boolean inWindow(int minute, int start, int end) {
        return start < end ? minute >= start && minute < end : minute >= start || minute < end;
    }

    private static int toMinutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private static LocalTime minutesToTime(int minute) {
        return LocalTime.of(minute / 60, minute % 60);
    }

    private static BigDecimal positive(BigDecimal value) {
        return value.signum() <= 0 ? BigDecimal.ZERO : value;
    }

    private static String strip(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
