package com.lvbosen.thermal.module.ops.health.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 健康评估历史趋势点。
 */
@Data
@Schema(description = "健康评估历史点")
public class HealthTrendVO {

    @Schema(description = "评估日期", example = "2026-11-30")
    private LocalDate assessDate;

    @Schema(description = "健康分", example = "92.24")
    private BigDecimal healthScore;

    @Schema(description = "当前效率", example = "4.40")
    private BigDecimal efficiencyCurrent;

    @Schema(description = "剩余寿命（年）", example = "11.8")
    private BigDecimal remainingLifeYears;
}
