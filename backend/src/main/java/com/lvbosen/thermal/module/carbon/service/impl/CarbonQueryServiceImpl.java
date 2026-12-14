package com.lvbosen.thermal.module.carbon.service.impl;

import com.lvbosen.thermal.common.accounting.SavingConstants;
import com.lvbosen.thermal.common.accounting.SavingMath;
import com.lvbosen.thermal.common.accounting.mapper.AccountingMapper;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.carbon.entity.CfgIndustryBenchmark;
import com.lvbosen.thermal.module.carbon.entity.StatCarbonAccounting;
import com.lvbosen.thermal.module.carbon.entity.StatMonthlyEfficiency;
import com.lvbosen.thermal.module.carbon.enums.BenchmarkMetric;
import com.lvbosen.thermal.module.carbon.mapper.CarbonIndicatorMapper;
import com.lvbosen.thermal.module.carbon.mapper.CfgIndustryBenchmarkMapper;
import com.lvbosen.thermal.module.carbon.mapper.StatCarbonAccountingMapper;
import com.lvbosen.thermal.module.carbon.mapper.StatMonthlyEfficiencyMapper;
import com.lvbosen.thermal.module.carbon.service.CarbonQueryService;
import com.lvbosen.thermal.module.carbon.support.CarbonConstants;
import com.lvbosen.thermal.module.carbon.vo.CarbonBenchmarkVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonMonthPointVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonRadarDimensionVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonRadarVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonTrendVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonYearlyVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * 能效碳排查询实现。
 *
 * <p>月度数据来自 {@code stat_monthly_efficiency} 与 {@code stat_carbon_accounting}；
 * 年度指标对月份求和，系统能效按年度供热量与年度系统电量重算（不是月度 COP 的算术平均）。
 * 查询不写库：聚合由 {@code CarbonMonthlyAggregateJob} 负责，页面与导出只读。</p>
 *
 * <p>年份缺省取最新电量聚合日期所在年份，避免演示数据截止后页面长期为空；
 * 超出 2000 至 2100 的年份按参数错误拒绝。</p>
 */
@Service
@RequiredArgsConstructor
public class CarbonQueryServiceImpl implements CarbonQueryService {

    private static final int MIN_YEAR = 2000;

    private static final int MAX_YEAR = 2100;

    private final StatMonthlyEfficiencyMapper efficiencyMapper;

    private final StatCarbonAccountingMapper carbonMapper;

    private final CfgIndustryBenchmarkMapper benchmarkMapper;

    private final CarbonIndicatorMapper indicatorMapper;

    private final AccountingMapper accountingMapper;

    @Override
    public CarbonYearlyVO yearly(Integer year) {
        int resolved = resolveYear(year);
        Map<String, StatMonthlyEfficiency> efficiencies = efficiencyByMonth(resolved);
        Map<String, StatCarbonAccounting> carbons = carbonByMonth(resolved);
        Map<String, CfgIndustryBenchmark> benchmarks = benchmarksByYear(resolved);

        BigDecimal heatGj = BigDecimal.ZERO;
        BigDecimal systemPower = BigDecimal.ZERO;
        BigDecimal wasteHeatGj = BigDecimal.ZERO;
        for (StatMonthlyEfficiency row : efficiencies.values()) {
            heatGj = heatGj.add(SavingMath.nvl(row.getHeatSupplyGj()));
            systemPower = systemPower.add(SavingMath.nvl(row.getTotalPowerKwh()));
            wasteHeatGj = wasteHeatGj.add(SavingMath.nvl(row.getWasteHeatGj()));
        }
        BigDecimal reductionT = BigDecimal.ZERO;
        for (StatCarbonAccounting row : carbons.values()) {
            reductionT = reductionT.add(SavingMath.nvl(row.getReduction()));
        }

        BigDecimal reductionTargetT = target(benchmarks, BenchmarkMetric.REDUCTION);
        CarbonYearlyVO vo = new CarbonYearlyVO();
        vo.setYear(resolved);
        vo.setMonthCount(monthKeys(efficiencies, carbons).size());
        vo.setStartMonth(firstMonth(efficiencies, carbons));
        vo.setEndMonth(lastMonth(efficiencies, carbons));
        vo.setHeatGj(SavingMath.display(heatGj));
        vo.setReductionT(SavingMath.display(reductionT));
        vo.setWasteHeatGj(SavingMath.display(wasteHeatGj));
        vo.setSystemCop(systemPower.signum() == 0
                ? null
                : SavingMath.display(SavingMath.divide(heatGj,
                        systemPower.multiply(SavingConstants.KWH_GJ))));
        vo.setReductionTargetT(reductionTargetT);
        vo.setReductionCompletionRate(reductionTargetT == null
                || reductionTargetT.signum() == 0
                ? null
                : SavingMath.display(reductionT.multiply(CarbonConstants.HUNDRED)
                        .divide(reductionTargetT, 10, RoundingMode.HALF_UP), 1));
        return vo;
    }

    @Override
    public CarbonTrendVO trend(Integer year) {
        int resolved = resolveYear(year);
        CarbonTrendVO vo = new CarbonTrendVO();
        vo.setYear(resolved);
        vo.setMonths(monthPoints(resolved,
                efficiencyByMonth(resolved), carbonByMonth(resolved)));
        return vo;
    }

    @Override
    public CarbonBenchmarkVO benchmark(Integer year) {
        int resolved = resolveYear(year);
        Map<String, StatMonthlyEfficiency> efficiencies = efficiencyByMonth(resolved);
        Map<String, StatCarbonAccounting> carbons = carbonByMonth(resolved);
        Map<String, CfgIndustryBenchmark> benchmarks = benchmarksByYear(resolved);

        CarbonBenchmarkVO vo = new CarbonBenchmarkVO();
        vo.setYear(resolved);
        vo.setBenchmarkYear(benchmarks.values().stream()
                .map(CfgIndustryBenchmark::getBenchmarkYear)
                .findFirst()
                .orElse(null));
        vo.setMonths(monthPoints(resolved, efficiencies, carbons));
        vo.setRadar(buildRadar(efficiencies, carbons, benchmarks));
        return vo;
    }

    /**
     * 固定返回 12 个点位；无聚合数据的月份保留占位并标记 hasData=false。
     */
    private List<CarbonMonthPointVO> monthPoints(int year,
                                                 Map<String, StatMonthlyEfficiency> efficiencies,
                                                 Map<String, StatCarbonAccounting> carbons) {
        List<CarbonMonthPointVO> points = new ArrayList<>(CarbonConstants.MONTHS_IN_YEAR);
        for (int month = 1; month <= CarbonConstants.MONTHS_IN_YEAR; month++) {
            String key = YearMonth.of(year, month).toString();
            StatMonthlyEfficiency efficiency = efficiencies.get(key);
            StatCarbonAccounting carbon = carbons.get(key);
            CarbonMonthPointVO point = new CarbonMonthPointVO();
            point.setMonth(key);
            point.setHasData(efficiency != null || carbon != null);
            point.setHeatGj(efficiency == null ? null : displayOrNull(efficiency.getHeatSupplyGj()));
            point.setSystemCop(efficiency == null ? null : displayOrNull(efficiency.getSystemCop()));
            point.setWasteHeatGj(efficiency == null ? null : displayOrNull(efficiency.getWasteHeatGj()));
            point.setIndustryAvgCop(efficiency == null ? null : displayOrNull(efficiency.getIndustryAvgCop()));
            point.setIndustryAdvancedCop(efficiency == null
                    ? null
                    : displayOrNull(efficiency.getIndustryAdvancedCop()));
            point.setReductionT(carbon == null ? null : displayOrNull(carbon.getReduction()));
            point.setBaseEmission(carbon == null ? null : displayOrNull(carbon.getBaseEmission()));
            point.setActualEmission(carbon == null ? null : displayOrNull(carbon.getActualEmission()));
            points.add(point);
        }
        return points;
    }

    /**
     * 雷达取年度内最新有聚合数据的月份：系统能效取月度聚合值，热泵能效按当月热量与热泵电量重算，
     * 锅炉效率取锅炉主机最新健康评估，减碳量按 1/12 年度目标对照。
     */
    private CarbonRadarVO buildRadar(Map<String, StatMonthlyEfficiency> efficiencies,
                                     Map<String, StatCarbonAccounting> carbons,
                                     Map<String, CfgIndustryBenchmark> benchmarks) {
        String month = lastMonth(efficiencies, carbons);
        CarbonRadarVO radar = new CarbonRadarVO();
        radar.setMonth(month);

        BigDecimal systemCop = null;
        BigDecimal heatPumpCop = null;
        BigDecimal reductionT = null;
        if (month != null) {
            StatMonthlyEfficiency efficiency = efficiencies.get(month);
            if (efficiency != null) {
                systemCop = displayOrNull(efficiency.getSystemCop());
                YearMonth yearMonth = YearMonth.parse(month);
                BigDecimal heatPumpEnergy = indicatorMapper.selectTypeEnergy(
                        yearMonth.atDay(1), yearMonth.atEndOfMonth(), SavingConstants.TYPE_HEAT_PUMP);
                if (SavingMath.nvl(heatPumpEnergy).signum() > 0) {
                    heatPumpCop = SavingMath.display(SavingMath.divide(efficiency.getHeatSupplyGj(),
                            heatPumpEnergy.multiply(SavingConstants.KWH_GJ)));
                }
            }
            StatCarbonAccounting carbon = carbons.get(month);
            reductionT = carbon == null ? null : displayOrNull(carbon.getReduction());
        }

        BigDecimal reductionTarget = target(benchmarks, BenchmarkMetric.REDUCTION);
        BigDecimal monthlyTarget = reductionTarget == null
                ? null
                : SavingMath.display(SavingMath.divide(reductionTarget,
                        CarbonConstants.MONTHS_PER_YEAR));

        List<CarbonRadarDimensionVO> dimensions = new ArrayList<>(4);
        dimensions.add(dimension(BenchmarkMetric.SYSTEM_COP, systemCop,
                target(benchmarks, BenchmarkMetric.SYSTEM_COP)));
        dimensions.add(dimension(BenchmarkMetric.HEAT_PUMP_COP, heatPumpCop,
                target(benchmarks, BenchmarkMetric.HEAT_PUMP_COP)));
        dimensions.add(dimension(BenchmarkMetric.BOILER_EFFICIENCY,
                displayOrNull(indicatorMapper.selectLatestTypeEfficiency(SavingConstants.TYPE_BOILER)),
                target(benchmarks, BenchmarkMetric.BOILER_EFFICIENCY)));
        dimensions.add(dimension(BenchmarkMetric.REDUCTION, reductionT, monthlyTarget));
        radar.setDimensions(dimensions);
        return radar;
    }

    private CarbonRadarDimensionVO dimension(BenchmarkMetric metric, BigDecimal actual, BigDecimal target) {
        CarbonRadarDimensionVO dimension = new CarbonRadarDimensionVO();
        dimension.setCode(metric.getCode());
        dimension.setLabel(metric.getLabel());
        dimension.setUnit(metric.getUnit());
        dimension.setActual(actual);
        dimension.setTarget(target);
        return dimension;
    }

    private BigDecimal target(Map<String, CfgIndustryBenchmark> benchmarks, BenchmarkMetric metric) {
        CfgIndustryBenchmark row = benchmarks.get(metric.getCode());
        return row == null || row.getTargetValue() == null
                ? null
                : SavingMath.display(row.getTargetValue());
    }

    private int resolveYear(Integer year) {
        if (year != null) {
            if (year < MIN_YEAR || year > MAX_YEAR) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "统计年份超出允许范围");
            }
            return year;
        }
        LocalDate latest = accountingMapper.selectLatestStatDate();
        return latest == null ? LocalDate.now().getYear() : latest.getYear();
    }

    private Map<String, StatMonthlyEfficiency> efficiencyByMonth(int year) {
        return efficiencyMapper.selectRange(yearStart(year), yearEnd(year)).stream()
                .collect(Collectors.toMap(StatMonthlyEfficiency::getStatMonth,
                        row -> row, (left, right) -> left, LinkedHashMap::new));
    }

    private Map<String, StatCarbonAccounting> carbonByMonth(int year) {
        return carbonMapper.selectRange(yearStart(year), yearEnd(year)).stream()
                .collect(Collectors.toMap(StatCarbonAccounting::getStatMonth,
                        row -> row, (left, right) -> left, LinkedHashMap::new));
    }

    private Map<String, CfgIndustryBenchmark> benchmarksByYear(int year) {
        return benchmarkMapper.selectByYear(year).stream()
                .collect(Collectors.toMap(CfgIndustryBenchmark::getMetricCode,
                        row -> row, (left, right) -> left));
    }

    private String yearStart(int year) {
        return year + "-01";
    }

    private String yearEnd(int year) {
        return year + "-12";
    }

    private TreeSet<String> monthKeys(Map<String, StatMonthlyEfficiency> efficiencies,
                                      Map<String, StatCarbonAccounting> carbons) {
        TreeSet<String> keys = new TreeSet<>(efficiencies.keySet());
        keys.addAll(carbons.keySet());
        return keys;
    }

    private String firstMonth(Map<String, StatMonthlyEfficiency> efficiencies,
                              Map<String, StatCarbonAccounting> carbons) {
        TreeSet<String> keys = monthKeys(efficiencies, carbons);
        return keys.isEmpty() ? null : keys.first();
    }

    private String lastMonth(Map<String, StatMonthlyEfficiency> efficiencies,
                             Map<String, StatCarbonAccounting> carbons) {
        TreeSet<String> keys = monthKeys(efficiencies, carbons);
        return keys.isEmpty() ? null : keys.last();
    }

    private BigDecimal displayOrNull(BigDecimal value) {
        return value == null ? null : SavingMath.display(value);
    }
}
