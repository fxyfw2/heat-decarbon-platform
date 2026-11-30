package com.lvbosen.thermal.module.analysis.run.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 区间蒸汽量汇总行，供管网损耗计算取数。
 */
@Data
public class RunSteamSumRow {

    private BigDecimal producedSteamT;

    private BigDecimal usedSteamT;
}
