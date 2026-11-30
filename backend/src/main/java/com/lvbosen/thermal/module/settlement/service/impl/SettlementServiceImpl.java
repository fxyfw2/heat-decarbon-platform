package com.lvbosen.thermal.module.settlement.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.accounting.EnergyDayRow;
import com.lvbosen.thermal.common.accounting.EnergyTier;
import com.lvbosen.thermal.common.accounting.PriceBook;
import com.lvbosen.thermal.common.accounting.PriceVersionRow;
import com.lvbosen.thermal.common.accounting.RunDayRow;
import com.lvbosen.thermal.common.accounting.SavingCalculator;
import com.lvbosen.thermal.common.accounting.SavingConstants;
import com.lvbosen.thermal.common.accounting.SavingMath;
import com.lvbosen.thermal.common.accounting.SavingResult;
import com.lvbosen.thermal.common.accounting.mapper.AccountingMapper;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.settlement.enums.SettlementType;
import com.lvbosen.thermal.module.settlement.service.SettlementService;
import com.lvbosen.thermal.module.settlement.support.SettlementConstants;
import com.lvbosen.thermal.module.settlement.vo.SettlementBoilerTierVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementBoilerVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementHeatPumpTierVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementHeatPumpVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPipeVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPriceDayVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementSummaryVO;
import com.lvbosen.thermal.module.system.entity.SysParam;
import com.lvbosen.thermal.module.system.mapper.SysParamMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 对账查询的结算试算实现。
 *
 * <p>试算不落库，按公共核算内核（{@link SavingCalculator}）计算三系统节费、分成、标煤与
 * 减碳，并组装成与正式单据同构的版面数据。与运行总览的差异集中在取数范围、严格程度与
 * 展示舍入：总览允许缺电价时按 0 兜底，试算必须拒绝缺价或缺日数据的区间；单据金额按
 * 展示值调用同一组节费公式重算，保证表内公式可复算，与总览的分位差异以单据为准
 * （ADR-0005、ADR-0008）。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {

    private static final int DEFAULT_RANGE_DAYS = 5;

    private static final int MAX_RANGE_DAYS = 366;

    private static final int AMOUNT_SCALE = 2;

    private static final int QUANTITY_SCALE = 2;

    private static final int INDICATOR_SCALE = 4;

    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private static final List<EnergyTier> BILL_TIERS = List.of(
            EnergyTier.SHARP, EnergyTier.PEAK, EnergyTier.FLAT,
            EnergyTier.VALLEY, EnergyTier.DEEP_VALLEY);

    private final AccountingMapper accountingMapper;

    private final SysParamMapper sysParamMapper;

    @Override
    public SettlementPreviewVO preview(LocalDate startDate, LocalDate endDate) {
        LocalDate[] period = resolvePeriod(startDate, endDate);
        LocalDate start = period[0];
        LocalDate end = period[1];

        List<EnergyDayRow> energyRows = accountingMapper.selectDailyEnergy(start, end);
        List<RunDayRow> runRows = accountingMapper.selectDailyRun(
                start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        if (energyRows.isEmpty() || runRows.isEmpty()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "所选区间缺少电量或运行侧计量数据，暂不能生成结算单");
        }
        List<LocalDate> missingData = missingDataDates(start, end, energyRows, runRows);
        if (!missingData.isEmpty()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "所选区间存在缺少日计量数据的日期：" + missingData.get(0)
                            + (missingData.size() > 1 ? " 等 " + missingData.size() + " 天" : "")
                            + "，请先补齐聚合数据");
        }

        PriceBook priceBook = PriceBook.of(accountingMapper.selectPrices(
                YearMonth.from(start).toString(), YearMonth.from(end).toString()));
        List<LocalDate> missingPrices = missingPriceDates(start, end, priceBook);
        if (!missingPrices.isEmpty()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "所选区间存在未配置生效电价的日期：" + missingPrices.get(0)
                            + (missingPrices.size() > 1 ? " 等 " + missingPrices.size() + " 天" : "")
                            + "，请先在电价配置中补齐");
        }

        Map<String, String> rawParams = loadRawParams();
        Map<String, BigDecimal> params = toNumericParams(rawParams);
        SavingResult result = SavingCalculator.calculate(energyRows, runRows, priceBook, params);
        return buildPreview(start, end, rawParams, params, result, priceBook);
    }

    /**
     * 解析试算周期：两个日期都为空时取最新完整数据日期往前 5 天；只传一个日期视为参数非法。
     */
    private LocalDate[] resolvePeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            LocalDate anchor = accountingMapper.selectLatestCompleteDate();
            if (anchor == null) {
                anchor = LocalDate.now();
            }
            return new LocalDate[]{anchor.minusDays(DEFAULT_RANGE_DAYS - 1L), anchor};
        }
        if (startDate == null || endDate == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "开始日期与结束日期需同时提供");
        }
        if (startDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "开始日期不能晚于结束日期");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (days > MAX_RANGE_DAYS) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "试算区间不能超过 " + MAX_RANGE_DAYS + " 天");
        }
        return new LocalDate[]{startDate, endDate};
    }

    /**
     * 区间内每一天都必须同时有电量日聚合与运行日汇总，缺一天就拒绝，避免少算后静默出单。
     */
    private List<LocalDate> missingDataDates(LocalDate start, LocalDate end,
                                             List<EnergyDayRow> energyRows, List<RunDayRow> runRows) {
        Set<LocalDate> energyDates = energyRows.stream()
                .map(EnergyDayRow::getStatDate)
                .collect(Collectors.toSet());
        Set<LocalDate> runDates = runRows.stream()
                .map(RunDayRow::getStatDate)
                .collect(Collectors.toSet());
        List<LocalDate> missing = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (!energyDates.contains(date) || !runDates.contains(date)) {
                missing.add(date);
            }
        }
        return missing;
    }

    private List<LocalDate> missingPriceDates(LocalDate start, LocalDate end, PriceBook priceBook) {
        List<LocalDate> missing = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (priceBook.priceOn(date) == null) {
                missing.add(date);
            }
        }
        return missing;
    }

    private SettlementPreviewVO buildPreview(LocalDate start, LocalDate end,
                                             Map<String, String> rawParams,
                                             Map<String, BigDecimal> params,
                                             SavingResult result, PriceBook priceBook) {
        SettlementHeatPumpVO heatPump = buildHeatPump(result, params);
        SettlementBoilerVO boiler = buildBoiler(result, params);
        SettlementPipeVO pipe = buildPipe(result, params);

        SettlementPreviewVO vo = new SettlementPreviewVO();
        vo.setProjectName(resolveProjectName(rawParams));
        vo.setSettlementNo("NO." + start + "~" + end);
        vo.setSettlementType(SettlementType.RANGE.name());
        vo.setSheetTitle("月度收益结算单");
        vo.setPeriodStart(start);
        vo.setPeriodEnd(end);
        vo.setPeriodLabel(start.format(PERIOD_FORMAT) + "-" + end.format(PERIOD_FORMAT));
        vo.setHeatPump(heatPump);
        vo.setBoiler(boiler);
        vo.setPipe(pipe);
        vo.setSummary(buildSummary(result, params,
                heatPump.getSavingIncome(), boiler.getSavingIncome(), pipe.getSavingIncome()));
        vo.setPriceNotes(buildPriceNotes(start, end, priceBook));
        return vo;
    }

    private SettlementHeatPumpVO buildHeatPump(SavingResult result, Map<String, BigDecimal> params) {
        BigDecimal heatPrice = SavingMath.display(
                value(params, SavingConstants.PARAM_HEAT_PRICE), AMOUNT_SCALE);
        BigDecimal heatSupply = SavingMath.display(result.getHeatGj(), QUANTITY_SCALE);

        List<SettlementHeatPumpTierVO> rows = new ArrayList<>();
        BigDecimal totalHeatPump = BigDecimal.ZERO;
        BigDecimal totalPump = BigDecimal.ZERO;
        BigDecimal totalPumpFee = BigDecimal.ZERO;
        BigDecimal totalFee = BigDecimal.ZERO;
        for (EnergyTier tier : BILL_TIERS) {
            BigDecimal heatPumpEnergy = SavingMath.display(
                    result.getHeatPumpEnergy().getTierEnergy(tier), QUANTITY_SCALE);
            BigDecimal pumpEnergy = SavingMath.display(
                    result.getPumpEnergy().getTierEnergy(tier), QUANTITY_SCALE);
            BigDecimal pumpFee = SavingMath.display(
                    result.getPumpEnergy().getTierFee(tier), AMOUNT_SCALE);
            BigDecimal fee = SavingMath.display(result.getHeatPumpEnergy().getTierFee(tier)
                    .add(result.getPumpEnergy().getTierFee(tier)), AMOUNT_SCALE);
            rows.add(heatPumpRow(tier, heatPumpEnergy, pumpEnergy, pumpFee, fee));
            totalHeatPump = totalHeatPump.add(heatPumpEnergy);
            totalPump = totalPump.add(pumpEnergy);
            totalPumpFee = totalPumpFee.add(pumpFee);
            totalFee = totalFee.add(fee);
        }
        rows.add(heatPumpRow(EnergyTier.TOTAL, totalHeatPump, totalPump, totalPumpFee, totalFee));

        BigDecimal income = SavingMath.display(
                SavingCalculator.heatPumpRevenue(heatSupply, heatPrice, totalFee), AMOUNT_SCALE);
        SettlementHeatPumpVO vo = new SettlementHeatPumpVO();
        vo.setAreaScope("GH");
        vo.setHeatSupplyGj(heatSupply);
        vo.setRows(rows);
        vo.setPumpFee(totalPumpFee);
        vo.setSavingIncome(income);
        vo.setFormulaDesc("热泵节费收益 = 改造前热量单价 × 热泵供应热量 − 热泵系统电费 = "
                + number(heatPrice, AMOUNT_SCALE) + " × " + number(heatSupply, QUANTITY_SCALE)
                + " − " + number(totalFee, AMOUNT_SCALE) + " = " + number(income, AMOUNT_SCALE) + " 元");
        return vo;
    }

    private SettlementHeatPumpTierVO heatPumpRow(EnergyTier tier, BigDecimal heatPumpEnergy,
                                                 BigDecimal pumpEnergy, BigDecimal pumpFee,
                                                 BigDecimal fee) {
        SettlementHeatPumpTierVO row = new SettlementHeatPumpTierVO();
        row.setTier(tier.name());
        row.setTierLabel(tier.getLabel());
        row.setHeatPumpEnergy(heatPumpEnergy);
        row.setPumpEnergy(pumpEnergy);
        row.setPumpFee(pumpFee);
        row.setFee(fee);
        return row;
    }

    private SettlementBoilerVO buildBoiler(SavingResult result, Map<String, BigDecimal> params) {
        BigDecimal gasPrice = SavingMath.display(
                value(params, SavingConstants.PARAM_GAS_PRICE), AMOUNT_SCALE);
        BigDecimal steamOutput = SavingMath.display(result.getBoilerSteamT(), QUANTITY_SCALE);
        BigDecimal gasAmount = SavingMath.display(result.getBoilerGasM3(), QUANTITY_SCALE);

        List<SettlementBoilerTierVO> rows = new ArrayList<>();
        BigDecimal totalEnergy = BigDecimal.ZERO;
        BigDecimal totalFee = BigDecimal.ZERO;
        for (EnergyTier tier : BILL_TIERS) {
            BigDecimal energy = SavingMath.display(
                    result.getBoilerEnergy().getTierEnergy(tier), QUANTITY_SCALE);
            BigDecimal fee = SavingMath.display(
                    result.getBoilerEnergy().getTierFee(tier), AMOUNT_SCALE);
            SettlementBoilerTierVO row = new SettlementBoilerTierVO();
            row.setTier(tier.name());
            row.setTierLabel(tier.getLabel());
            row.setEnergy(energy);
            row.setFee(fee);
            rows.add(row);
            totalEnergy = totalEnergy.add(energy);
            totalFee = totalFee.add(fee);
        }
        SettlementBoilerTierVO totalRow = new SettlementBoilerTierVO();
        totalRow.setTier(EnergyTier.TOTAL.name());
        totalRow.setTierLabel(EnergyTier.TOTAL.getLabel());
        totalRow.setEnergy(totalEnergy);
        totalRow.setFee(totalFee);
        rows.add(totalRow);

        BigDecimal income = SavingMath.display(
                SavingCalculator.boilerRevenue(gasAmount, gasPrice, totalFee), AMOUNT_SCALE);
        SettlementBoilerVO vo = new SettlementBoilerVO();
        vo.setAreaScope("GH");
        vo.setSteamOutputT(steamOutput);
        vo.setRows(rows);
        vo.setSavingIncome(income);
        vo.setCoefficientDesc("电锅炉折算天然气系数：冬季 "
                + number(value(params, SavingConstants.PARAM_BOILER_WINTER), AMOUNT_SCALE)
                + " m³/t、非冬季 "
                + number(value(params, SavingConstants.PARAM_BOILER_NONWINTER), AMOUNT_SCALE)
                + " m³/t；燃气单价 " + number(gasPrice, AMOUNT_SCALE) + " 元/m³");
        vo.setFormulaDesc("电锅炉节费收益 = 产汽量折算燃气量 × 燃气单价 − 电锅炉电费 = "
                + number(gasAmount, QUANTITY_SCALE) + " m³ × " + number(gasPrice, AMOUNT_SCALE)
                + " − " + number(totalFee, AMOUNT_SCALE) + " = " + number(income, AMOUNT_SCALE) + " 元");
        return vo;
    }

    private SettlementPipeVO buildPipe(SavingResult result, Map<String, BigDecimal> params) {
        BigDecimal lossBefore = value(params, SavingConstants.PARAM_LOSS_BEFORE);
        BigDecimal lossAfter = value(params, SavingConstants.PARAM_LOSS_AFTER);
        BigDecimal steamPrice = SavingMath.display(
                value(params, SavingConstants.PARAM_STEAM_PRICE), AMOUNT_SCALE);
        BigDecimal produced = SavingMath.display(result.getProducedSteamT(), QUANTITY_SCALE);
        BigDecimal used = SavingMath.display(result.getUsedSteamT(), QUANTITY_SCALE);
        BigDecimal saved = SavingMath.display(
                produced.multiply(lossBefore.subtract(lossAfter)), QUANTITY_SCALE);
        BigDecimal income = SavingMath.display(
                SavingCalculator.pipeRevenue(saved, steamPrice), AMOUNT_SCALE);

        SettlementPipeVO vo = new SettlementPipeVO();
        vo.setAreaScope("H");
        vo.setProducedSteamT(produced);
        vo.setUsedSteamT(used);
        vo.setLossBefore(lossBefore);
        vo.setLossAfter(lossAfter);
        vo.setSteamPrice(steamPrice);
        vo.setSavedSteamT(saved);
        vo.setSavingIncome(income);
        vo.setFormulaDesc("管网节费收益 =（改造前管网损耗比例 − 改造后管网损耗比例）× 生产蒸汽量 × 蒸汽单价 = ("
                + percent(lossBefore) + " − " + percent(lossAfter) + ") × "
                + number(produced, QUANTITY_SCALE) + " × " + number(steamPrice, AMOUNT_SCALE)
                + " = " + number(income, AMOUNT_SCALE) + " 元");
        return vo;
    }

    private SettlementSummaryVO buildSummary(SavingResult result, Map<String, BigDecimal> params,
                                             BigDecimal heatPumpIncome, BigDecimal boilerIncome,
                                             BigDecimal pipeIncome) {
        BigDecimal totalIncome = heatPumpIncome.add(boilerIncome).add(pipeIncome);

        BigDecimal ownerRatio = value(params, SettlementConstants.PARAM_SHARE_OWNER);
        BigDecimal investorRatio = value(params, SettlementConstants.PARAM_SHARE_INVESTOR);
        BigDecimal ratioSum = ownerRatio.add(investorRatio);
        if (ownerRatio.signum() < 0 || investorRatio.signum() < 0 || ratioSum.signum() <= 0) {
            log.warn("EMC 分成比例非法，回退默认值：owner={}, investor={}", ownerRatio, investorRatio);
            ownerRatio = SettlementConstants.DEFAULT_OWNER_RATIO;
            investorRatio = SettlementConstants.DEFAULT_INVESTOR_RATIO;
            ratioSum = ownerRatio.add(investorRatio);
        }
        BigDecimal ownerShare = SavingMath.display(totalIncome.multiply(ownerRatio)
                .divide(ratioSum, 10, RoundingMode.HALF_UP), AMOUNT_SCALE);
        BigDecimal investorShare = totalIncome.subtract(ownerShare);

        BigDecimal totalTce = SavingMath.display(result.getHeatPumpTce(), INDICATOR_SCALE)
                .add(SavingMath.display(result.getBoilerTce(), INDICATOR_SCALE))
                .add(SavingMath.display(result.getPipeTce(), INDICATOR_SCALE));
        BigDecimal totalReduction = SavingMath.display(result.getHeatPumpCarbonT(), INDICATOR_SCALE)
                .add(SavingMath.display(result.getBoilerCarbonT(), INDICATOR_SCALE))
                .add(SavingMath.display(result.getPipeCarbonT(), INDICATOR_SCALE));

        SettlementSummaryVO vo = new SettlementSummaryVO();
        vo.setTotalIncome(totalIncome);
        vo.setOwnerShare(ownerShare);
        vo.setInvestorShare(investorShare);
        vo.setTotalSavingTce(totalTce);
        vo.setTotalReductionTco2(totalReduction);
        return vo;
    }

    private List<SettlementPriceDayVO> buildPriceNotes(LocalDate start, LocalDate end,
                                                       PriceBook priceBook) {
        List<SettlementPriceDayVO> notes = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            PriceVersionRow price = priceBook.priceOn(date);
            if (price == null) {
                continue;
            }
            SettlementPriceDayVO note = new SettlementPriceDayVO();
            note.setDate(date);
            note.setSharpPrice(SavingMath.display(price.getSharpPrice(), 4));
            note.setPeakPrice(SavingMath.display(price.getPeakPrice(), 4));
            note.setFlatPrice(SavingMath.display(price.getFlatPrice(), 4));
            note.setValleyPrice(SavingMath.display(price.getValleyPrice(), 4));
            note.setDeepValleyPrice(SavingMath.display(price.getDeepValleyPrice(), 4));
            notes.add(note);
        }
        return notes;
    }

    private Map<String, String> loadRawParams() {
        List<SysParam> params = sysParamMapper.selectList(
                Wrappers.<SysParam>lambdaQuery()
                        .in(SysParam::getParamKey, SettlementConstants.PARAM_KEYS));
        return params.stream().collect(Collectors.toMap(
                SysParam::getParamKey, SysParam::getParamValue, (left, right) -> left));
    }

    private Map<String, BigDecimal> toNumericParams(Map<String, String> rawParams) {
        Map<String, BigDecimal> values = new HashMap<>(SettlementConstants.NUMERIC_DEFAULTS);
        for (String key : SettlementConstants.PARAM_KEYS) {
            if (!values.containsKey(key)) {
                continue;
            }
            String raw = rawParams.get(key);
            if (raw == null) {
                continue;
            }
            try {
                values.put(key, new BigDecimal(raw));
            } catch (NumberFormatException ex) {
                log.warn("结算参数不是合法数字，使用默认值：key={}, value={}", key, raw);
            }
        }
        return values;
    }

    private String resolveProjectName(Map<String, String> rawParams) {
        String name = rawParams.get(SettlementConstants.PARAM_PROJECT_NAME);
        return name == null || name.isBlank()
                ? SettlementConstants.DEFAULT_PROJECT_NAME
                : name;
    }

    private static BigDecimal value(Map<String, BigDecimal> params, String key) {
        return SettlementConstants.numericValue(params, key);
    }

    private static String number(BigDecimal value, int scale) {
        return SavingMath.display(value, scale).toPlainString();
    }

    private static String percent(BigDecimal ratio) {
        return number(SavingMath.nvl(ratio).movePointRight(2), AMOUNT_SCALE) + "%";
    }
}
