package com.lvbosen.thermal.module.carbon.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.accounting.EnergyAccumulator;
import com.lvbosen.thermal.common.accounting.EnergyDayRow;
import com.lvbosen.thermal.common.accounting.PriceBook;
import com.lvbosen.thermal.common.accounting.RunDayRow;
import com.lvbosen.thermal.common.accounting.SavingCalculator;
import com.lvbosen.thermal.common.accounting.SavingConstants;
import com.lvbosen.thermal.common.accounting.SavingMath;
import com.lvbosen.thermal.common.accounting.SavingResult;
import com.lvbosen.thermal.common.accounting.mapper.AccountingMapper;
import com.lvbosen.thermal.module.carbon.entity.CfgIndustryBenchmark;
import com.lvbosen.thermal.module.carbon.entity.StatCarbonAccounting;
import com.lvbosen.thermal.module.carbon.entity.StatMonthlyEfficiency;
import com.lvbosen.thermal.module.carbon.enums.BenchmarkMetric;
import com.lvbosen.thermal.module.carbon.mapper.CfgIndustryBenchmarkMapper;
import com.lvbosen.thermal.module.carbon.mapper.StatCarbonAccountingMapper;
import com.lvbosen.thermal.module.carbon.mapper.StatMonthlyEfficiencyMapper;
import com.lvbosen.thermal.module.carbon.service.CarbonAggregateService;
import com.lvbosen.thermal.module.carbon.support.CarbonConstants;
import com.lvbosen.thermal.module.system.entity.SysParam;
import com.lvbosen.thermal.module.system.mapper.SysParamMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 能效碳排月度聚合实现。
 *
 * <p>取数与运行总览、结算试算同源：电量来自 {@code stat_energy_sharing_daily}，
 * 热量与汽量来自 {@code stat_run_data} 小时行，公式由 {@link SavingCalculator} 统一给出。
 * 与总览的差异只在落库：本服务把每月结果固化为两行聚合数据，并把当月行业基准快照写入
 * 能效表，供后续对标与报告导出复算。</p>
 *
 * <p>月内电量或运行数据任一侧缺失时跳过该月：缺少运行数据会把供热量与基准燃气量记为 0，
 * 缺少电量会把实际排放记为 0，两种情况都会产出失真的减碳量。已有行按月份更新，
 * 不删除后重建，避免逻辑删除占用唯一键。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarbonAggregateServiceImpl implements CarbonAggregateService {

    private static final int EMISSION_SCALE = 8;

    private final AccountingMapper accountingMapper;

    private final SysParamMapper sysParamMapper;

    private final StatMonthlyEfficiencyMapper efficiencyMapper;

    private final StatCarbonAccountingMapper carbonMapper;

    private final CfgIndustryBenchmarkMapper benchmarkMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int aggregateYear(int year) {
        Map<String, BigDecimal> params = loadParams();
        Map<String, CfgIndustryBenchmark> benchmarks = benchmarkMapper.selectByYear(year).stream()
                .collect(Collectors.toMap(CfgIndustryBenchmark::getMetricCode,
                        row -> row, (left, right) -> left));
        int count = 0;
        for (int month = 1; month <= CarbonConstants.MONTHS_IN_YEAR; month++) {
            if (aggregateMonth(YearMonth.of(year, month), params, benchmarks)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 聚合单月；返回是否写入。
     */
    private boolean aggregateMonth(YearMonth month, Map<String, BigDecimal> params,
                                   Map<String, CfgIndustryBenchmark> benchmarks) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        List<EnergyDayRow> energyRows = accountingMapper.selectDailyEnergy(start, end);
        List<RunDayRow> runRows = accountingMapper.selectDailyRun(
                start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        if (energyRows.isEmpty() || runRows.isEmpty()) {
            log.debug("能效碳排跳过不完整月份：month={}, energyRows={}, runRows={}",
                    month, energyRows.size(), runRows.size());
            return false;
        }

        SavingResult result = SavingCalculator.calculate(energyRows, runRows, PriceBook.of(List.of()), params);

        BigDecimal gasFactor = SavingMath.param(params, SavingConstants.PARAM_GAS_FACTOR);
        BigDecimal gridFactor = SavingMath.param(params, SavingConstants.PARAM_GRID_FACTOR);
        BigDecimal wasteRatio = params.getOrDefault(CarbonConstants.PARAM_WASTE_HEAT_RATIO,
                CarbonConstants.DEFAULT_WASTE_HEAT_RATIO);

        BigDecimal heatGj = SavingMath.display(result.getHeatGj());
        BigDecimal gasConsumption = SavingMath.display(result.getHeatPumpGasM3()
                .add(result.getBoilerGasM3())
                .add(result.getPipeGasM3()));
        BigDecimal baseEmission = SavingMath.display(gasConsumption.multiply(gasFactor)
                .divide(SavingConstants.THOUSAND, EMISSION_SCALE, RoundingMode.HALF_UP));
        BigDecimal powerConsumption = SavingMath.display(energy(result.getHeatPumpEnergy())
                .add(energy(result.getPumpEnergy()))
                .add(energy(result.getBoilerEnergy())));
        BigDecimal actualEmission = SavingMath.display(powerConsumption.multiply(gridFactor)
                .divide(SavingConstants.THOUSAND, EMISSION_SCALE, RoundingMode.HALF_UP));
        BigDecimal reduction = baseEmission.subtract(actualEmission);

        BigDecimal systemPower = SavingMath.display(energy(result.getHeatPumpEnergy())
                .add(energy(result.getPumpEnergy())));
        BigDecimal systemCop = SavingMath.display(SavingMath.divide(heatGj,
                systemPower.multiply(SavingConstants.KWH_GJ)));
        BigDecimal wasteHeatGj = SavingMath.display(heatGj.multiply(wasteRatio));

        saveEfficiency(month, heatGj, systemPower, systemCop, wasteHeatGj, benchmarks);
        saveCarbon(month, baseEmission, actualEmission, reduction,
                gasConsumption, powerConsumption, gasFactor, gridFactor);
        return true;
    }

    private void saveEfficiency(YearMonth month, BigDecimal heatGj, BigDecimal systemPower,
                                BigDecimal systemCop, BigDecimal wasteHeatGj,
                                Map<String, CfgIndustryBenchmark> benchmarks) {
        CfgIndustryBenchmark systemBenchmark = benchmarks.get(BenchmarkMetric.SYSTEM_COP.getCode());
        StatMonthlyEfficiency row = new StatMonthlyEfficiency();
        row.setStatMonth(month.toString());
        row.setHeatSupplyGj(heatGj);
        row.setTotalPowerKwh(systemPower);
        row.setSystemCop(systemCop);
        row.setWasteHeatGj(wasteHeatGj);
        row.setIndustryAvgCop(systemBenchmark == null ? null : systemBenchmark.getIndustryAvg());
        row.setIndustryAdvancedCop(systemBenchmark == null ? null : systemBenchmark.getIndustryAdvanced());

        List<StatMonthlyEfficiency> existing = efficiencyMapper.selectRange(
                month.toString(), month.toString());
        if (existing.isEmpty()) {
            efficiencyMapper.insert(row);
            return;
        }
        efficiencyMapper.update(null, Wrappers.<StatMonthlyEfficiency>lambdaUpdate()
                .eq(StatMonthlyEfficiency::getId, existing.get(0).getId())
                .set(StatMonthlyEfficiency::getHeatSupplyGj, row.getHeatSupplyGj())
                .set(StatMonthlyEfficiency::getTotalPowerKwh, row.getTotalPowerKwh())
                .set(StatMonthlyEfficiency::getSystemCop, row.getSystemCop())
                .set(StatMonthlyEfficiency::getWasteHeatGj, row.getWasteHeatGj())
                .set(StatMonthlyEfficiency::getIndustryAvgCop, row.getIndustryAvgCop())
                .set(StatMonthlyEfficiency::getIndustryAdvancedCop, row.getIndustryAdvancedCop()));
    }

    private void saveCarbon(YearMonth month, BigDecimal baseEmission, BigDecimal actualEmission,
                            BigDecimal reduction, BigDecimal gasConsumption, BigDecimal powerConsumption,
                            BigDecimal gasFactor, BigDecimal gridFactor) {
        StatCarbonAccounting row = new StatCarbonAccounting();
        row.setStatMonth(month.toString());
        row.setBaseEmission(baseEmission);
        row.setActualEmission(actualEmission);
        row.setReduction(reduction);
        row.setGasConsumption(gasConsumption);
        row.setPowerConsumption(powerConsumption);
        row.setGasFactor(gasFactor);
        row.setGridFactor(gridFactor);
        row.setRemark("按月自动聚合：基准燃气量 × 天然气因子 − 外购电量 × 电网因子");

        List<StatCarbonAccounting> existing = carbonMapper.selectRange(
                month.toString(), month.toString());
        if (existing.isEmpty()) {
            carbonMapper.insert(row);
            return;
        }
        carbonMapper.update(null, Wrappers.<StatCarbonAccounting>lambdaUpdate()
                .eq(StatCarbonAccounting::getId, existing.get(0).getId())
                .set(StatCarbonAccounting::getBaseEmission, row.getBaseEmission())
                .set(StatCarbonAccounting::getActualEmission, row.getActualEmission())
                .set(StatCarbonAccounting::getReduction, row.getReduction())
                .set(StatCarbonAccounting::getGasConsumption, row.getGasConsumption())
                .set(StatCarbonAccounting::getPowerConsumption, row.getPowerConsumption())
                .set(StatCarbonAccounting::getGasFactor, row.getGasFactor())
                .set(StatCarbonAccounting::getGridFactor, row.getGridFactor())
                .set(StatCarbonAccounting::getRemark, row.getRemark()));
    }

    private BigDecimal energy(EnergyAccumulator accumulator) {
        return SavingMath.nvl(accumulator.getEnergy());
    }

    /**
     * 读取核算参数；碳排只用排放因子、燃气热值、折算系数与余热占比，
     * 电价不参与碳排核算，因此计算器使用空电价簿。
     */
    private Map<String, BigDecimal> loadParams() {
        List<String> keys = new ArrayList<>(SavingConstants.ACCOUNTING_PARAM_KEYS);
        keys.add(CarbonConstants.PARAM_WASTE_HEAT_RATIO);
        List<SysParam> rows = sysParamMapper.selectList(
                Wrappers.<SysParam>lambdaQuery().in(SysParam::getParamKey, keys));
        Map<String, BigDecimal> values = new HashMap<>(SavingConstants.NUMERIC_DEFAULTS);
        values.put(CarbonConstants.PARAM_WASTE_HEAT_RATIO, CarbonConstants.DEFAULT_WASTE_HEAT_RATIO);
        for (SysParam param : rows) {
            try {
                values.put(param.getParamKey(), new BigDecimal(param.getParamValue()));
            } catch (NumberFormatException ex) {
                log.warn("能效碳排参数不是合法数字，使用默认值：key={}, value={}",
                        param.getParamKey(), param.getParamValue());
            }
        }
        return values;
    }
}
