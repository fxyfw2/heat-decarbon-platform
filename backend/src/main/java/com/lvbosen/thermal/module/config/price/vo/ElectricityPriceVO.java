package com.lvbosen.thermal.module.config.price.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 电价方案列表项。同一月份可存在多个版本，以生效日期区分。
 */
@Data
@Schema(description = "电价方案")
public class ElectricityPriceVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "所属月份 yyyy-MM", example = "2026-10")
    private String priceMonth;

    @Schema(description = "生效日期", example = "2026-10-16")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;

    @Schema(description = "尖时电价（元/kWh）", example = "1.1898")
    private BigDecimal sharpPrice;

    @Schema(description = "峰时电价（元/kWh）", example = "0.9913")
    private BigDecimal peakPrice;

    @Schema(description = "平时电价（元/kWh）", example = "0.5766")
    private BigDecimal flatPrice;

    @Schema(description = "谷时电价（元/kWh）", example = "0.2411")
    private BigDecimal valleyPrice;

    @Schema(description = "深谷时电价（元/kWh）", example = "0.1799")
    private BigDecimal deepValleyPrice;

    @Schema(description = "更新时间", example = "2026-08-28 10:26:02")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
