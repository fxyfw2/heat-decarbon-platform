package com.lvbosen.thermal.module.analysis.run.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 区间蒸汽量汇总，供管网损耗计算取数。
 *
 * <p>生产汽量取 H 区入口蒸汽流量累计，使用汽量取末端蒸汽流量累计；
 * 二者按小时行汇总后折算为吨，与对账单据的“生产蒸汽量 / 使用蒸汽量”口径一致。</p>
 */
@Data
@Schema(description = "区间蒸汽量汇总")
public class RunSteamSummaryVO {

    @Schema(description = "生产汽量（t），H 区入口蒸汽流量累计")
    private BigDecimal producedSteamT;

    @Schema(description = "使用汽量（t），末端蒸汽流量累计")
    private BigDecimal usedSteamT;
}
