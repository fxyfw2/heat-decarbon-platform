package com.lvbosen.thermal.module.monitor.overview.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.accounting.PriceBook;
import com.lvbosen.thermal.common.accounting.SavingCalculator;
import com.lvbosen.thermal.common.accounting.SavingConstants;
import com.lvbosen.thermal.common.accounting.SavingMath;
import com.lvbosen.thermal.common.accounting.SavingResult;
import com.lvbosen.thermal.common.accounting.mapper.AccountingMapper;
import com.lvbosen.thermal.module.monitor.overview.OverviewPeriod;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewBenchmarkRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewHealthRow;
import com.lvbosen.thermal.module.monitor.overview.mapper.OverviewMapper;
import com.lvbosen.thermal.module.monitor.overview.service.OverviewService;
import com.lvbosen.thermal.module.monitor.overview.support.OverviewConstants;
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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 运行总览指标实现。
 *
 * <p>三组周期指标统一按“基准情景 − 实际情景”核算，按热泵、电锅炉、管网三个系统分解。
 * 具体公式与取数集中在 {@link SavingCalculator}，与结算试算共用同一口径（ADR-0008）；
 * 本类只负责周期锚点、能效对照与展示舍入。合计由三个分项舍入后相加，保证页面
 * “合计 = 分项之和”。电费按日匹配当月生效电价版本，跨月区间不会用同一价格覆盖全段。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OverviewServiceImpl implements OverviewService {

    private static final BigDecimal HOURS_PER_DAY = new BigDecimal("24");

    private final OverviewMapper overviewMapper;

    private final AccountingMapper accountingMapper;

    private final SysParamMapper sysParamMapper;

    @Override
    public OverviewVO getOverview(OverviewPeriod period) {
        LocalDate anchor = resolveAnchorDate();
        LocalDate start = period.startOf(anchor);

        Map<String, BigDecimal> params = loadParams();
        PriceBook priceBook = PriceBook.of(accountingMapper.selectPrices(
                YearMonth.from(start).toString(), YearMonth.from(anchor).toString()));
        Map<String, OverviewBenchmarkRow> benchmarks = loadBenchmarks(anchor.getYear());

        SavingResult result = SavingCalculator.calculate(
                accountingMapper.selectDailyEnergy(start, anchor),
                accountingMapper.selectDailyRun(start.atStartOfDay(), anchor.plusDays(1).atStartOfDay()),
                priceBook, params);
        if (!result.getMissingPriceDates().isEmpty()) {
            Set<YearMonth> missingPriceMonths = result.getMissingPriceDates().stream()
                    .map(YearMonth::from)
                    .collect(Collectors.toSet());
            log.warn("运行总览存在缺少有效电价的月份，相关电费按 0 计：{}", missingPriceMonths);
        }

        OverviewVO vo = new OverviewVO();
        vo.setPeriod(period.name());
        vo.setPeriodLabel(period.getLabel());
        vo.setStartDate(start);
        vo.setEndDate(anchor);
        vo.setAnchorDate(anchor);
        vo.setSaving(toSaving(result.getHeatPumpTce(), result.getBoilerTce(), result.getPipeTce()));
        vo.setCarbon(toCarbon(result.getHeatPumpCarbonT(), result.getBoilerCarbonT(), result.getPipeCarbonT()));
        vo.setRevenue(toRevenue(result.getHeatPumpRevenue(), result.getBoilerRevenue(), result.getPipeRevenue()));
        vo.setEfficiency(toEfficiency(result, params, benchmarks, anchor));
        return vo;
    }

    /**
     * 统计锚点：优先取当天；若当天已超过最新聚合日期（演示数据截止后），回退到最新日期，
     * 避免总览长期显示 0。实时接入后最新日期即为当天，回退不会触发。
     */
    private LocalDate resolveAnchorDate() {
        LocalDate today = LocalDate.now();
        LocalDate latest = accountingMapper.selectLatestStatDate();
        if (latest == null) {
            return today;
        }
        return latest.isBefore(today) ? latest : today;
    }

    private OverviewSavingVO toSaving(BigDecimal heatPump, BigDecimal boiler, BigDecimal pipe) {
        OverviewSavingVO vo = new OverviewSavingVO();
        vo.setHeatPumpTce(SavingMath.display(heatPump));
        vo.setBoilerTce(SavingMath.display(boiler));
        vo.setPipeTce(SavingMath.display(pipe));
        vo.setTotalTce(vo.getHeatPumpTce().add(vo.getBoilerTce()).add(vo.getPipeTce()));
        return vo;
    }

    private OverviewCarbonVO toCarbon(BigDecimal heatPump, BigDecimal boiler, BigDecimal pipe) {
        OverviewCarbonVO vo = new OverviewCarbonVO();
        vo.setHeatPumpT(SavingMath.display(heatPump));
        vo.setBoilerT(SavingMath.display(boiler));
        vo.setPipeT(SavingMath.display(pipe));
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
        return SavingMath.display(SavingMath.nvl(yuan).divide(
                SavingConstants.TEN_THOUSAND, 8, RoundingMode.HALF_UP));
    }

    private OverviewEfficiencyVO toEfficiency(SavingResult result, Map<String, BigDecimal> params,
                                              Map<String, OverviewBenchmarkRow> benchmarks, LocalDate anchor) {
        BigDecimal heatPumpEnergy = result.getHeatPumpEnergy().getEnergy();
        BigDecimal systemEnergy = heatPumpEnergy.add(result.getPumpEnergy().getEnergy());

        OverviewHealthRow heatPumpHealth = overviewMapper.selectLatestHealth(
                OverviewConstants.DEVICE_HEAT_PUMP);
        OverviewHealthRow boilerHealth = overviewMapper.selectLatestHealth(
                OverviewConstants.DEVICE_BOILER);

        BigDecimal heatPumpCop = SavingMath.divide(
                result.getHeatGj(), heatPumpEnergy.multiply(SavingConstants.KWH_GJ));

        BigDecimal hours = BigDecimal.valueOf((long) result.getActiveDates().size())
                .multiply(HOURS_PER_DAY);
        BigDecimal heatPumpPower = SavingMath.divide(heatPumpEnergy, hours);
        BigDecimal boilerPower = SavingMath.divide(result.getBoilerEnergy().getEnergy(), hours);

        OverviewEfficiencyVO vo = new OverviewEfficiencyVO();
        vo.setScop(SavingMath.display(SavingMath.divide(
                result.getHeatGj(), systemEnergy.multiply(SavingConstants.KWH_GJ))));
        vo.setScopBaseline(SavingMath.display(params.get(OverviewConstants.PARAM_SCOP_BASELINE)));
        vo.setScopIndustryAvg(benchmarkValue(benchmarks.get(OverviewConstants.METRIC_SYSTEM_COP),
                BenchmarkField.AVERAGE));
        vo.setScopIndustryAdvanced(benchmarkValue(benchmarks.get(OverviewConstants.METRIC_SYSTEM_COP),
                BenchmarkField.ADVANCED));
        vo.setHeatPumpCop(SavingMath.display(heatPumpCop));
        vo.setHeatPumpCopIndustryAvg(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_HEAT_PUMP_COP), BenchmarkField.AVERAGE));
        vo.setHeatPumpCopIndustryAdvanced(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_HEAT_PUMP_COP), BenchmarkField.ADVANCED));
        vo.setBoilerEfficiency(boilerHealth == null
                ? null
                : SavingMath.display(boilerHealth.getEfficiencyCurrent()));
        vo.setBoilerEfficiencyIndustryAvg(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_BOILER_EFFICIENCY), BenchmarkField.AVERAGE));
        vo.setBoilerEfficiencyIndustryAdvanced(benchmarkValue(
                benchmarks.get(OverviewConstants.METRIC_BOILER_EFFICIENCY), BenchmarkField.ADVANCED));
        vo.setHeatPumpPowerKw(SavingMath.display(heatPumpPower, 2));
        vo.setBoilerPowerKw(SavingMath.display(boilerPower, 2));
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
        return value == null ? null : SavingMath.display(value);
    }

    private Map<String, BigDecimal> loadParams() {
        List<SysParam> params = sysParamMapper.selectList(
                Wrappers.<SysParam>lambdaQuery().in(SysParam::getParamKey, OverviewConstants.PARAM_KEYS));
        Map<String, BigDecimal> values = new HashMap<>(SavingConstants.NUMERIC_DEFAULTS);
        values.put(OverviewConstants.PARAM_SCOP_BASELINE, OverviewConstants.DEFAULT_SCOP_BASELINE);
        for (SysParam param : params) {
            try {
                values.put(param.getParamKey(), new BigDecimal(param.getParamValue()));
            } catch (NumberFormatException ex) {
                log.warn("运行总览参数不是合法数字，使用默认值：key={}, value={}",
                        param.getParamKey(), param.getParamValue());
            }
        }
        return values;
    }

    private Map<String, OverviewBenchmarkRow> loadBenchmarks(int year) {
        return overviewMapper.selectBenchmarks(year).stream()
                .collect(Collectors.toMap(OverviewBenchmarkRow::getMetricCode,
                        row -> row, (left, right) -> left));
    }

    private enum BenchmarkField {
        AVERAGE,
        ADVANCED
    }
}
