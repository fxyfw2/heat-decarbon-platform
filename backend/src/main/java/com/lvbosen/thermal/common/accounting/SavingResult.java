package com.lvbosen.thermal.common.accounting;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * 三系统“基准情景 − 实际情景”核算结果。
 *
 * <p>收益、减碳与标煤均按热泵、电锅炉、管网三个系统分别给出；分项先各自舍入到 4 位，
 * 再由调用方相加得到合计，保证页面“合计 = 分项之和”。电锅炉收益允许为负，不做截零。</p>
 */
@Data
public class SavingResult {

    /**
     * 热泵机组电量（不含循环泵）。
     */
    private EnergyAccumulator heatPumpEnergy = new EnergyAccumulator();

    /**
     * 循环泵电量，属于热泵系统。
     */
    private EnergyAccumulator pumpEnergy = new EnergyAccumulator();

    /**
     * 电锅炉主机与辅机电量。
     */
    private EnergyAccumulator boilerEnergy = new EnergyAccumulator();

    private BigDecimal heatGj = BigDecimal.ZERO;

    private BigDecimal boilerSteamT = BigDecimal.ZERO;

    private BigDecimal producedSteamT = BigDecimal.ZERO;

    private BigDecimal usedSteamT = BigDecimal.ZERO;

    private BigDecimal savedSteamT = BigDecimal.ZERO;

    /**
     * 热泵基准燃气量（m3）。
     */
    private BigDecimal heatPumpGasM3 = BigDecimal.ZERO;

    /**
     * 电锅炉基准燃气量（m3）。
     */
    private BigDecimal boilerGasM3 = BigDecimal.ZERO;

    /**
     * 管网节约汽量折算的基准燃气量（m3）。
     */
    private BigDecimal pipeGasM3 = BigDecimal.ZERO;

    private BigDecimal heatPumpRevenue = BigDecimal.ZERO;

    private BigDecimal boilerRevenue = BigDecimal.ZERO;

    private BigDecimal pipeRevenue = BigDecimal.ZERO;

    private BigDecimal heatPumpCarbonT = BigDecimal.ZERO;

    private BigDecimal boilerCarbonT = BigDecimal.ZERO;

    private BigDecimal pipeCarbonT = BigDecimal.ZERO;

    private BigDecimal heatPumpTce = BigDecimal.ZERO;

    private BigDecimal boilerTce = BigDecimal.ZERO;

    private BigDecimal pipeTce = BigDecimal.ZERO;

    private Set<LocalDate> activeDates = new HashSet<>();

    private Set<LocalDate> missingPriceDates = new HashSet<>();
}
