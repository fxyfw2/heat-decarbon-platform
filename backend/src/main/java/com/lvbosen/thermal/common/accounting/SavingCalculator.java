package com.lvbosen.thermal.common.accounting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 三系统节能收益、减碳与标煤的公共计算器。
 *
 * <p>口径来自设计文档 §4.2.1 与 ADR-0005：</p>
 * <ul>
 *   <li>热泵 = 改造前热量单价 × 供热量 − 热泵系统电费（主机 + 循环泵）；</li>
 *   <li>电锅炉 = 产汽量折算燃气量 × 燃气单价 − 电锅炉电费（主机 + 辅机）；</li>
 *   <li>管网 =（改造前损耗比 − 改造后损耗比）× 生产汽量 × 蒸汽单价。</li>
 * </ul>
 * <p>减碳 = 基准燃气排放 − 实际电量排放，标煤 = 基准燃气折标煤 − 实际电量折标煤。
 * 电费按日匹配生效电价；缺价日期记入结果，由调用方决定兜底或拒绝。</p>
 */
public final class SavingCalculator {

    private static final int TON_SCALE = 8;

    private SavingCalculator() {
    }

    public static SavingResult calculate(List<EnergyDayRow> energyRows, List<RunDayRow> runRows,
                                         PriceBook priceBook, Map<String, BigDecimal> params) {
        SavingResult result = new SavingResult();

        for (EnergyDayRow row : energyRows) {
            EnergyAccumulator target = switch (row.getTypeCode()) {
                case SavingConstants.TYPE_HEAT_PUMP -> result.getHeatPumpEnergy();
                case SavingConstants.TYPE_CIRCULATOR -> result.getPumpEnergy();
                case SavingConstants.TYPE_BOILER -> result.getBoilerEnergy();
                default -> null;
            };
            if (target == null) {
                continue;
            }
            result.getActiveDates().add(row.getStatDate());
            PriceVersionRow price = priceBook.priceOn(row.getStatDate());
            if (price == null) {
                result.getMissingPriceDates().add(row.getStatDate());
            }
            target.add(row, price);
        }

        BigDecimal lossDiff = SavingMath.param(params, SavingConstants.PARAM_LOSS_BEFORE)
                .subtract(SavingMath.param(params, SavingConstants.PARAM_LOSS_AFTER));
        for (RunDayRow row : runRows) {
            BigDecimal boilerSteamT = toTonnes(row.getBoilerFlowKg());
            BigDecimal hAreaSteamT = toTonnes(row.getHAreaFlowKg());
            BigDecimal savedSteamT = hAreaSteamT.multiply(lossDiff);
            BigDecimal gasCoefficient = winterCoefficient(row.getStatDate(), params);

            result.setHeatGj(result.getHeatGj().add(SavingMath.nvl(row.getHeatSupplyGj())));
            result.setBoilerSteamT(result.getBoilerSteamT().add(boilerSteamT));
            result.setBoilerGasM3(result.getBoilerGasM3().add(boilerSteamT.multiply(gasCoefficient)));
            result.setProducedSteamT(result.getProducedSteamT().add(hAreaSteamT));
            result.setUsedSteamT(result.getUsedSteamT().add(toTonnes(row.getTerminalFlowKg())));
            result.setSavedSteamT(result.getSavedSteamT().add(savedSteamT));
            result.setPipeGasM3(result.getPipeGasM3().add(savedSteamT.multiply(gasCoefficient)));
        }

        BigDecimal heatPrice = SavingMath.param(params, SavingConstants.PARAM_HEAT_PRICE);
        BigDecimal gasPrice = SavingMath.param(params, SavingConstants.PARAM_GAS_PRICE);
        BigDecimal steamPrice = SavingMath.param(params, SavingConstants.PARAM_STEAM_PRICE);
        BigDecimal gasFactor = SavingMath.param(params, SavingConstants.PARAM_GAS_FACTOR);
        BigDecimal gridFactor = SavingMath.param(params, SavingConstants.PARAM_GRID_FACTOR);
        BigDecimal coalElectricity = SavingMath.param(params, SavingConstants.PARAM_COAL_ELECTRICITY);
        BigDecimal coalGas = SavingMath.param(params, SavingConstants.PARAM_COAL_GAS);

        BigDecimal heatPumpEnergy = result.getHeatPumpEnergy().getEnergy()
                .add(result.getPumpEnergy().getEnergy());
        BigDecimal heatPumpFee = result.getHeatPumpEnergy().getFee()
                .add(result.getPumpEnergy().getFee());
        BigDecimal boilerEnergy = result.getBoilerEnergy().getEnergy();
        BigDecimal boilerFee = result.getBoilerEnergy().getFee();

        BigDecimal heatPumpGas = SavingMath.divide(
                result.getHeatGj(), SavingMath.param(params, SavingConstants.PARAM_GAS_HEAT));
        result.setHeatPumpGasM3(heatPumpGas);
        result.setHeatPumpRevenue(heatPumpRevenue(result.getHeatGj(), heatPrice, heatPumpFee));
        result.setHeatPumpCarbonT(toTonnes(heatPumpGas.multiply(gasFactor)
                .subtract(heatPumpEnergy.multiply(gridFactor))));
        result.setHeatPumpTce(toTonnes(heatPumpGas.multiply(coalGas)
                .subtract(heatPumpEnergy.multiply(coalElectricity))));

        result.setBoilerRevenue(boilerRevenue(result.getBoilerGasM3(), gasPrice, boilerFee));
        result.setBoilerCarbonT(toTonnes(result.getBoilerGasM3().multiply(gasFactor)
                .subtract(boilerEnergy.multiply(gridFactor))));
        result.setBoilerTce(toTonnes(result.getBoilerGasM3().multiply(coalGas)
                .subtract(boilerEnergy.multiply(coalElectricity))));

        result.setPipeRevenue(pipeRevenue(result.getSavedSteamT(), steamPrice));
        result.setPipeCarbonT(toTonnes(result.getPipeGasM3().multiply(gasFactor)));
        result.setPipeTce(toTonnes(result.getPipeGasM3().multiply(coalGas)));
        return result;
    }

    /**
     * 热泵节费公式；结算单据可用展示舍入后的入参调用，保证表内公式可复算。
     */
    public static BigDecimal heatPumpRevenue(BigDecimal heatGj, BigDecimal heatPrice, BigDecimal fee) {
        return SavingMath.nvl(heatGj).multiply(SavingMath.nvl(heatPrice))
                .subtract(SavingMath.nvl(fee));
    }

    /**
     * 电锅炉节费公式；入参为产汽量折算后的燃气量。
     */
    public static BigDecimal boilerRevenue(BigDecimal gasM3, BigDecimal gasPrice, BigDecimal fee) {
        return SavingMath.nvl(gasM3).multiply(SavingMath.nvl(gasPrice))
                .subtract(SavingMath.nvl(fee));
    }

    /**
     * 管网节费公式；入参为节约汽量与改造前蒸汽单价。
     */
    public static BigDecimal pipeRevenue(BigDecimal savedSteamT, BigDecimal steamPrice) {
        return SavingMath.nvl(savedSteamT).multiply(SavingMath.nvl(steamPrice));
    }

    private static BigDecimal winterCoefficient(LocalDate date, Map<String, BigDecimal> params) {
        return SavingConstants.WINTER_MONTHS.contains(date.getMonth())
                ? SavingMath.param(params, SavingConstants.PARAM_BOILER_WINTER)
                : SavingMath.param(params, SavingConstants.PARAM_BOILER_NONWINTER);
    }

    private static BigDecimal toTonnes(BigDecimal kilograms) {
        return SavingMath.nvl(kilograms).divide(SavingConstants.THOUSAND, TON_SCALE, RoundingMode.HALF_UP);
    }
}
