package com.lvbosen.thermal.module.settlement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 备注区的单日电价。
 */
@Data
@Schema(description = "备注区单日电价")
public class SettlementPriceDayVO {

    @Schema(description = "日期", example = "2026-08-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "尖时电价（元/kWh）", example = "1.1898")
    private BigDecimal sharpPrice;

    @Schema(description = "峰时电价（元/kWh）", example = "0.9915")
    private BigDecimal peakPrice;

    @Schema(description = "平时电价（元/kWh）", example = "0.5766")
    private BigDecimal flatPrice;

    @Schema(description = "谷时电价（元/kWh）", example = "0.2413")
    private BigDecimal valleyPrice;

    @Schema(description = "深谷时电价（元/kWh）", example = "0.1802")
    private BigDecimal deepValleyPrice;
}
