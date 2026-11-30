package com.lvbosen.thermal.module.dispatch.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * T+1 回看：预测热量、实际热量、偏差率与模型可信结论。
 */
@Data
@Schema(description = "T+1 回看")
public class ForecastReviewVO {

    @Schema(description = "被回看的预测日", example = "2026-11-29")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reviewDate;

    @Schema(description = "预测与实测是否齐全，可生成回看")
    private Boolean hasData;

    @Schema(description = "预测热量（GJ）", example = "468.00")
    private BigDecimal predictedHeatGj;

    @Schema(description = "实际热量（GJ）", example = "452.00")
    private BigDecimal actualHeatGj;

    @Schema(description = "有符号偏差率（小数）", example = "0.0350")
    private BigDecimal deviationRate;

    @Schema(description = "有符号偏差率（%）", example = "3.50")
    private BigDecimal deviationPercent;

    @Schema(description = "模型结论编码：TRUSTED / DOUBTFUL / UNTRUSTED", example = "TRUSTED")
    private String conclusion;

    @Schema(description = "模型结论名称", example = "模型可信")
    private String conclusionLabel;

    @Schema(description = "可信阈值（小数）", example = "0.10")
    private BigDecimal threshold;

    @Schema(description = "可信阈值（%）", example = "10.00")
    private BigDecimal thresholdPercent;

    @Schema(description = "回看生成时间", example = "2026-11-30 00:10:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;

    @Schema(description = "回看说明")
    private String remark;
}
