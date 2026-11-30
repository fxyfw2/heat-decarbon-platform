package com.lvbosen.thermal.module.monitor.overview.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.monitor.overview.OverviewPeriod;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewBenchmarkRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewDailyEnergyRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewDailyRunRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewHealthRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewPriceRow;
import com.lvbosen.thermal.module.monitor.overview.mapper.OverviewMapper;
import com.lvbosen.thermal.module.monitor.overview.service.OverviewService;
import com.lvbosen.thermal.module.monitor.overview.support.OverviewConstants;
import com.lvbosen.thermal.module.monitor.overview.support.OverviewMath;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewCarbonVO;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewEfficiencyVO;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewRevenueVO;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewSavingVO;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewVO;
import com.lvbosen.thermal.module.system.entity.SysParam;
import com.lvbosen.thermal.module.system.mapper.SysParamMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 运行总览指标实现。
 *
 * <p>三组周期指标统一按“基准情景 − 实际情景”核算，按热泵、电锅炉、管网三个系统分解：</p>
 * <ul>
 *   <li>热泵：基准燃气量 = 供热量 ÷ 天然气热值；实际电量为热泵机组与循环泵电量之和；</li>
 *   <li>电锅炉：基准燃气量 = 产汽量 × 冬/非冬折算系数；实际电量为锅炉及辅机电量；</li>
 *   <li>管网：节约汽量 = 生产汽量 ×（改造前损耗比 − 改造后损耗比），按节约汽量折算燃气。</li>
 * </ul>
 * <p>收益按设计文档三条节费公式计算：热泵为“改造前热量单价 × 供热量 − 当期电费”，
 * 电锅炉为“产汽折算燃气量 × 燃气单价 − 当期电费”，管网为“节约汽量 × 蒸汽单价”；
 * 减碳与标煤分别按排放因子、折标煤系数计算。合计由三个分项舍入后相加，保证页面
 * “合计 = 分项之和”。电费按日匹配当月生效电价版本，跨月区间不会用同一价格覆盖全段。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OverviewServiceImpl implements OverviewService {

    private static final String TYPE_HEAT_PUMP = OverviewConstants.TYPE_HEAT_PUMP;

    private static final String TYPE_CIRCULATOR = OverviewConstants.TYPE_CIRCULATOR;

    private static final String TYPE_BOILER = OverviewConstants.TYPE_BOILER;

    private static final BigDecimal HOURS_PER_DAY = new BigDecimal("24");

    private static final BigDecimal KWH_GJ = OverviewConstants.KWH_GJ;

    private static final BigDecimal THOUSAND = OverviewConstants.THOUSAND;

    private static final BigDecimal TEN_THOUSAND = OverviewConstants.TEN_THOUSAND;

    private final OverviewMapper overviewMapper;

    private final SysParamMapper sysParamMapper;

    @Override
    public OverviewVO getOverview(OverviewPeriod period) {
        LocalDate anchor = resolveAnchorDate();
        LocalDate start = period.startOf(anchor);

        List<OverviewDailyEnergyRow> energyRows = overviewMapper.selectDailyEnergy(start, anchor);
        List<OverviewDailyRunRow> runRows = overviewMapper.selectDailyRun(
                start.atStartOfDay(), anchor.plusDays(1).atStartOfDay());
        Map<String, BigDecimal> params = loadParams();
        Map<YearMonth, List<OverviewPriceRow>> prices = loadPrices(start, anchor);
        Map<String, OverviewBenchmarkRow> benchmarks = loadBenchmarks(anchor.getYear());

        EnergyTotals heatPump = new EnergyTotals();
        EnergyTotals pumps = new EnergyTotals();
        EnergyTotals boiler = new EnergyTotals();
        Set<LocalDate> activeDates = new HashSet<>();
        Set<YearMonth> missingPriceMonths = new HashSet<>();
        for (OverviewDailyEnergyRow row : energyRows) {
            EnergyTotals target = switch (row.getTypeCode()) {
                case TYPE_HEAT_PUMP -> heatPump;
                case TYPE_CIRCULATOR -> pumps;
                case TYPE_BOILER -> boiler;
                default -> null;
            };
            if (target == null) {
                continue;
            }
            activeDates.add(row.getStatDate());
            OverviewPriceRow price = priceOn(prices, row.getStatDate());
            if (price == null) {
                missingPriceMonths.add(YearMonth.from(row.getStatDate()));
            }
            target.add(row, price);
        }
        if (!missingPriceMonths.isEmpty()) {
            log.warn("运行总览存在缺少有效电价的月份，相关电费按 0 计：{}", missingPriceMonths);
        }

        RunTotals run = new RunTotals();
        BigDecimal lossDiff = params.get(OverviewConstants.PARAM_LOSS_BEFORE)
                .subtract(params.get(OverviewConstants.PARAM_LOSS_AFTER));
        for (OverviewDailyRunRow row : runRows) {
            BigDecimal boilerSteamT = OverviewMath.nvl(row.getBoilerFlowKg())
                    .divide(THOUSAND, 8, RoundingMode.HALF_UP);
            BigDecimal hAreaSteamT = OverviewMath.nvl(row.getHAreaFlowKg())
                    .divide(THOUSAND, 8, RoundingMode.HALF_UP);
            BigDecimal savedSteamT = hAreaSteamT.multiply(lossDiff);
            BigDecimal gasCoefficient = winterCoefficient(row.getStatDate(), params);

            run.heatGj = run.heatGj.add(OverviewMath.nvl(row.getHeatSupplyGj()));
            run.boilerGasM3 = run.boilerGasM3.add(boilerSteamT.multiply(gasCoefficient));
            run.savedSteamT = run.savedSteamT.add(savedSteamT);
            run.pipeGasM3 = run.pipeGasM3.add(savedSteamT.multiply(gasCoefficient));
        }

        BigDecimal heatPrice = params.get(OverviewConstants.PARAM_HEAT_PRICE);
        BigDecimal gasPrice = params.get(OverviewConstants.PARAM_GAS_PRICE);
        BigDecimal steamPrice = params.get(OverviewConstants.PARAM_STEAM_PRICE);
        BigDecimal gasFactor = params.get(OverviewConstants.PARAM_GAS_FACTOR);
        BigDecimal gridFactor = params.get(OverviewConstants.PARAM_GRID_FACTOR);
        BigDecimal coalElectricity = params.get(OverviewConstants.PARAM_COAL_ELECTRICITY);
        BigDecimal coalGas = params.get(OverviewConstants.PARAM_COAL_GAS);

        BigDecimal heatPumpEnergy = heatPump.energy.add(pumps.energy);
        BigDecimal heatPumpCost = heatPump.cost.add(pumps.cost);
        BigDecimal heatPumpGas = OverviewMath.divide(
                run.heatGj, params.get(OverviewConstants.PARAM_GAS_HEAT));

        BigDecimal heatPumpRevenueYuan = run.heatGj.multiply(heatPrice).subtract(heatPumpCost);
        BigDecimal heatPumpCarbonT = heatPumpGas.multiply(gasFactor)
                .subtract(heatPumpEnergy.multiply(gridFactor))
                .divide(THOUSAND, 8, RoundingMode.HALF_UP);
        BigDecimal heatPumpTce = heatPumpGas.multiply(coalGas)
                .subtract(heatPumpEnergy.multiply(coalElectricity))
                .divide(THOUSAND, 8, RoundingMode.HALF_UP);

        BigDecimal boilerRevenueYuan = run.boilerGasM3.multiply(gasPrice).subtract(boiler.cost);
        BigDecimal boilerCarbonT = run.boilerGasM3.multiply(gasFactor)
                .subtract(boiler.energy.multiply(gridFactor))
                .divide(THOUSAND, 8, RoundingMode.HALF_UP);
        BigDecimal boilerTce = run.boilerGasM3.multiply(coalGas)
                .subtract(boiler.energy.multiply(coalElectricity))
                .divide(THOUSAND, 8, RoundingMode.HALF_UP);

        BigDecimal pipeRevenueYuan = run.savedSteamT.multiply(steamPrice);
        BigDecimal pipeCarbonT = run.pipeGasM3.multiply(gasFactor)
                .divide(THOUSAND, 8, RoundingMode.HALF_UP);
        BigDecimal pipeTce = run.pipeGasM3.multiply(coalGas)
                .divide(THOUSAND, 8, RoundingMode.HALF_UP);

        OverviewVO vo = new OverviewVO();
        vo.setPeriod(period.name());
        vo.setPeriodLabel(period.getLabel());
        vo.setStartDate(start);
        vo.setEndDate(anchor);
        vo.setAnchorDate(anchor);
        vo.setSaving(toSaving(heatPumpTce, boilerTce, pipeTce));
        vo.setCarbon(toCarbon(heatPumpCarbonT, boilerCarbonT, pipeCarbonT));
        vo.setRevenue(toRevenue(heatPumpRevenueYuan, boilerRevenueYuan, pipeRevenueYuan));
        vo.setEfficiency(toEfficiency(heatPump, pumps, boiler, run, activeDates, params, benchmarks, anchor));
        return vo;
    }

    /**
     * 统计锚点：优先取当天；若当天已超过最新聚合日期（演示数据截止后），回退到最新日期，
     * 避免总览长期显示 0。实时接入后最新日期即为当天，回退不会触发。
     */
    private LocalDate resolveAnchorDate() {
        LocalDate today = LocalDate.now();
        LocalDate latest = overviewMapper.selectLatestStatDate();
        if (latest == null) {
            return today;
        }
        return latest.isBefore(today) ? latest : today;
    }

    private OverviewSavingVO toSaving(BigDecimal heatPump, BigDecimal boiler, BigDecimal pipe) {
        OverviewSavingVO vo = new OverviewSavingVO();
        vo.setHeatPumpTce(OverviewMath.display(heatPump));
        vo.setBoilerTce(OverviewMath.display(boiler));
        vo.setPipeTce(OverviewMath.display(pipe));
        vo.setTotalTce(vo.getHeatPumpTce().add(vo.getBoilerTce()).add(vo.getPipeTce()));
        return vo;
    }

    private OverviewCarbonVO toCarbon(BigDecimal heatPump, BigDecimal boiler, BigDecimal pipe) {
        OverviewCarbonVO vo = new OverviewCarbonVO();
        vo.setHeatPumpT(OverviewMath.display(heatPump));
        vo.setBoilerT(OverviewMath.display(boiler));
        vo.setPipeT(OverviewMath.display(pipe));
        vo.setTotalT(vo.getHeatPumpT().add(vo.getBoilerT()).add(vo.getPipeT()));
        return vo;
    }

    private OverviewRevenueVO toRevenue(BigDecimal heatPumpYuan, BigDecimal boilerYuan, BigDecimal pipeYuan) {
        OverviewRevenueVO vo = new OverviewRevenueVO();
        vo.setHeatPumpWan(toWan(heatPumpYuan));
        vo.setBoilerWan(toWan(boilerYuan));
        vo.setPipeWan(toWan(pipeYuan));
        vo.setTotalWan(vo.getHeatPumpWan().add(vo.getBoilerWan()).add(vo.getPipeWan()));
        return vo;
    }

    private BigDecimal toWan(BigDecimal yuan) {
        return OverviewMath.display(OverviewMath.nvl(yuan).divide(TEN_THOUSAND, 8, RoundingMode.HALF_UP));
    }

    private OverviewEfficiencyVO toEfficiency(EnergyTotals heatPump, EnergyTotals pumps, EnergyTotals boiler,
                                              RunTotals run, Set<LocalDate> activeDates,
                                              Map<String, BigDecimal> params,
                                              Map<String, OverviewBenchmarkRow> benchmarks,
                                              LocalDate anchor) {
        BigDecimal heatPumpEnergy = heatPump.energy;
        BigDecimal systemEnergy = heatPumpEnergy.add(pumps.energy);

        OverviewHealthRow heatPumpHealth = overviewMapper.selectLatestHealth(
                OverviewConstants.DEVICE_HEAT_PUMP);
        OverviewHealthRow boilerHealth = overviewMapper.selectLatestHealth(
                OverviewConstants.DEVICE_BOILER);

        BigDecimal heatPumpCop = OverviewMath.divide(run.heatGj, heatPumpEnergy.multiply(KWH_GJ));

        BigDecimal hours = BigDecimal.valueOf((long) activeDates.size()).multiply(HOURS_PER_DAY);
        BigDecimal heatPumpPower = OverviewMath.divide(heatPumpEnergy, hours);
        BigDecimal boilerPower = OverviewMath.divide(boiler.energy, hours);

        OverviewEfficiencyVO vo = new OverviewEfficiencyVO();
        vo.setScop(OverviewMath.display(OverviewMath.divide(
                run.heatGj, systemEnergy.multiply(KWH_GJ))));
        vo.setScopBaseline(OverviewMath.display(params.get(OverviewConstants.PARAM_SCOP_BASELINE)));
        vo.setScopIndustryAvg(benchmarkValue(benchmarks.get(OverviewConstants.METRIC_SYSTEM_COP),
                BenchmarkField.AVERAGE));
        vo.setScopIndustryAdvanced(benchmarkValue(benchmarks.get(OverviewConstants.METRIC_SYSTEM_COP),
                BenchmarkField.ADVANCED));
        vo.setHeatPumpCop(OverviewMath.display(heatPumpCop));
        vo.setHeatPumpCopIndustryAvg(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_HEAT_PUMP_COP), BenchmarkField.AVERAGE));
        vo.setHeatPumpCopIndustryAdvanced(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_HEAT_PUMP_COP), BenchmarkField.ADVANCED));
        vo.setBoilerEfficiency(boilerHealth == null
                ? null
                : OverviewMath.display(boilerHealth.getEfficiencyCurrent()));
        vo.setBoilerEfficiencyIndustryAvg(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_BOILER_EFFICIENCY), BenchmarkField.AVERAGE));
        vo.setBoilerEfficiencyIndustryAdvanced(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_BOILER_EFFICIENCY), BenchmarkField.ADVANCED));
        vo.setHeatPumpPowerKw(OverviewMath.display(heatPumpPower, 2));
        vo.setBoilerPowerKw(OverviewMath.display(boilerPower, 2));
        vo.setBenchmarkYear(anchor.getYear());
        vo.setHealthAssessDate(boilerHealth != null
                ? boilerHealth.getAssessDate()
                : heatPumpHealth == null ? null : heatPumpHealth.getAssessDate());
        return vo;
    }

    private BigDecimal benchmarkValue(OverviewBenchmarkRow row, BenchmarkField field) {
        if (row == null) {
            return null;
        }
        BigDecimal value = field == BenchmarkField.AVERAGE ? row.getIndustryAvg() : row.getIndustryAdvanced();
        return value == null ? null : OverviewMath.display(value);
    }

    private Map<String, BigDecimal> loadParams() {
        List<SysParam> params = sysParamMapper.selectList(
                Wrappers.<SysParam>lambdaQuery().in(SysParam::getParamKey, OverviewConstants.PARAM_KEYS));
        Map<String, String> rawValues = params.stream()
                .collect(Collectors.toMap(SysParam::getParamKey, SysParam::getParamValue, (left, right) -> left));

        Map<String, BigDecimal> values = new HashMap<>();
        for (String key : OverviewConstants.PARAM_KEYS) {
            String fallback = OverviewConstants.PARAM_DEFAULTS.get(key);
            String raw = rawValues.getOrDefault(key, fallback);
            try {
                values.put(key, new BigDecimal(raw));
            } catch (NumberFormatException ex) {
                log.warn("运行总览参数不是合法数字，使用默认值：key={}, value={}, default={}", key, raw, fallback);
                values.put(key, new BigDecimal(fallback));
            }
        }
        return values;
    }

    private Map<YearMonth, List<OverviewPriceRow>> loadPrices(LocalDate start, LocalDate end) {
        List<OverviewPriceRow> rows = overviewMapper.selectPrices(
                YearMonth.from(start).toString(), YearMonth.from(end).toString());
        return rows.stream().collect(Collectors.groupingBy(
                row -> YearMonth.parse(row.getPriceMonth()),
                TreeMap::new,
                Collectors.toList()));
    }

    /**
     * 取生效日期不晚于指定日期的最近一版电价。
     *
     * <p>当月没有配置、或当月所有版本都晚于该日时返回 null，由调用方按 0 电费处理并告警；
     * 不能用尚未生效的版本代替当期价格。</p>
     */
    private OverviewPriceRow priceOn(Map<YearMonth, List<OverviewPriceRow>> prices, LocalDate date) {
        List<OverviewPriceRow> versions = prices.get(YearMonth.from(date));
        if (versions == null || versions.isEmpty()) {
            return null;
        }
        OverviewPriceRow selected = null;
        for (OverviewPriceRow version : versions) {
            if (version.getEffectiveDate().isAfter(date)) {
                break;
            }
            selected = version;
        }
        return selected;
    }

    private Map<String, OverviewBenchmarkRow> loadBenchmarks(int year) {
        return overviewMapper.selectBenchmarks(year).stream()
                .collect(Collectors.toMap(OverviewBenchmarkRow::getMetricCode,
                        row -> row, (left, right) -> left));
    }

    private BigDecimal winterCoefficient(LocalDate date, Map<String, BigDecimal> params) {
        return OverviewConstants.WINTER_MONTHS.contains(date.getMonth())
                ? params.get(OverviewConstants.PARAM_BOILER_WINTER)
                : params.get(OverviewConstants.PARAM_BOILER_NONWINTER);
    }

    private enum BenchmarkField {
        AVERAGE,
        ADVANCED
    }

    /**
     * 单个系统的电量与电费累计。
     */
    private static final class EnergyTotals {

        private BigDecimal energy = BigDecimal.ZERO;

        private BigDecimal cost = BigDecimal.ZERO;

        private void add(OverviewDailyEnergyRow row, OverviewPriceRow price) {
            energy = energy.add(OverviewMath.nvl(row.getTotalEnergy()));
            if (price == null) {
                return;
            }
            cost = cost
                    .add(OverviewMath.nvl(row.getSharpEnergy()).multiply(OverviewMath.nvl(price.getSharpPrice())))
                    .add(OverviewMath.nvl(row.getPeakEnergy()).multiply(OverviewMath.nvl(price.getPeakPrice())))
                    .add(OverviewMath.nvl(row.getFlatEnergy()).multiply(OverviewMath.nvl(price.getFlatPrice())))
                    .add(OverviewMath.nvl(row.getValleyEnergy()).multiply(OverviewMath.nvl(price.getValleyPrice())))
                    .add(OverviewMath.nvl(row.getDeepValleyEnergy())
                            .multiply(OverviewMath.nvl(price.getDeepValleyPrice())));
        }
    }

    /**
     * 运行侧区间累计：供热量、锅炉产汽、生产汽量与按日折算的基准燃气量。
     */
    private static final class RunTotals {

        private BigDecimal heatGj = BigDecimal.ZERO;

        private BigDecimal boilerGasM3 = BigDecimal.ZERO;

        private BigDecimal savedSteamT = BigDecimal.ZERO;

        private BigDecimal pipeGasM3 = BigDecimal.ZERO;
    }
}
