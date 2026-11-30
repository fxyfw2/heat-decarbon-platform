package com.lvbosen.thermal.module.dispatch.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 优化调度四项指标：今日预测热负荷、预计节省电费、当前电价档位与蓄热水箱充热量。
 */
@Data
@Schema(description = "优化调度指标")
public class DispatchIndicatorVO {

    @Schema(description = "预测日期", example = "2026-11-30")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate forecastDate;

    @Schema(description = "当日是否存在模型预测数据")
    private Boolean hasForecast;

    @Schema(description = "今日预测热负荷（MWh）", example = "138.3")
    private BigDecimal predictedHeatMwh;

    @Schema(description = "预计节省电费（元）", example = "7640.00")
    private BigDecimal expectedSavingYuan;

    @Schema(description = "当前电价档位编码", example = "PEAK")
    private String priceTier;

    @Schema(description = "当前电价档位名称", example = "峰段")
    private String priceTierLabel;

    @Schema(description = "当前电价（元/kWh）", example = "1.0050")
    private BigDecimal currentPrice;

    @Schema(description = "当前电价版本的生效日期", example = "2026-11-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate priceEffectiveDate;

    @Schema(description = "蓄热水箱充热量（%）", example = "79.0")
    private BigDecimal storageChargePct;

    @Schema(description = "蓄热水箱容量（GJ）", example = "1200.00")
    private BigDecimal storageCapacityGj;

    @Schema(description = "蓄热水箱当前存热量（GJ）", example = "948.00")
    private BigDecimal storageHeatGj;

    @Schema(description = "预测生成时间", example = "2026-11-30 06:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime forecastGeneratedAt;
}
