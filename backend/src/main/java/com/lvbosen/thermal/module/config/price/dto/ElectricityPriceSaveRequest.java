package com.lvbosen.thermal.module.config.price.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lvbosen.thermal.module.config.price.PriceRegex;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 电价方案新增/编辑入参。月份与生效日期在编辑时不可变更。
 */
@Data
@Schema(description = "电价方案保存入参")
public class ElectricityPriceSaveRequest {

    @NotBlank(message = "所属月份不能为空")
    @Pattern(regexp = PriceRegex.MONTH, message = "所属月份格式应为 yyyy-MM")
    @Schema(description = "所属月份 yyyy-MM", example = "2026-10")
    private String priceMonth;

    @NotNull(message = "生效日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "生效日期，须落在所属月份内", example = "2026-10-16")
    private LocalDate effectiveDate;

    @NotNull(message = "尖时电价不能为空")
    @DecimalMin(value = "0.0000", message = "尖时电价不能为负数")
    @DecimalMax(value = "10.0000", message = "尖时电价不能超过 10 元/kWh")
    @Digits(integer = 2, fraction = 4, message = "尖时电价最多保留 4 位小数")
    @Schema(description = "尖时电价（元/kWh）", example = "1.1898")
    private BigDecimal sharpPrice;

    @NotNull(message = "峰时电价不能为空")
    @DecimalMin(value = "0.0000", message = "峰时电价不能为负数")
    @DecimalMax(value = "10.0000", message = "峰时电价不能超过 10 元/kWh")
    @Digits(integer = 2, fraction = 4, message = "峰时电价最多保留 4 位小数")
    @Schema(description = "峰时电价（元/kWh）", example = "0.9913")
    private BigDecimal peakPrice;

    @NotNull(message = "平时电价不能为空")
    @DecimalMin(value = "0.0000", message = "平时电价不能为负数")
    @DecimalMax(value = "10.0000", message = "平时电价不能超过 10 元/kWh")
    @Digits(integer = 2, fraction = 4, message = "平时电价最多保留 4 位小数")
    @Schema(description = "平时电价（元/kWh）", example = "0.5766")
    private BigDecimal flatPrice;

    @NotNull(message = "谷时电价不能为空")
    @DecimalMin(value = "0.0000", message = "谷时电价不能为负数")
    @DecimalMax(value = "10.0000", message = "谷时电价不能超过 10 元/kWh")
    @Digits(integer = 2, fraction = 4, message = "谷时电价最多保留 4 位小数")
    @Schema(description = "谷时电价（元/kWh）", example = "0.2411")
    private BigDecimal valleyPrice;

    @NotNull(message = "深谷时电价不能为空")
    @DecimalMin(value = "0.0000", message = "深谷时电价不能为负数")
    @DecimalMax(value = "10.0000", message = "深谷时电价不能超过 10 元/kWh")
    @Digits(integer = 2, fraction = 4, message = "深谷时电价最多保留 4 位小数")
    @Schema(description = "深谷时电价（元/kWh）", example = "0.1799")
    private BigDecimal deepValleyPrice;
}
