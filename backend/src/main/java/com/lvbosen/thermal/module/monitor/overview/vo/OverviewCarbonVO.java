package com.lvbosen.thermal.module.monitor.overview.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 总览减碳指标，单位 tCO2；合计等于三个分项之和。
 */
@Data
@Schema(description = "总览减碳指标（tCO2）")
public class OverviewCarbonVO {

    @Schema(description = "合计减碳量（tCO2）")
    private BigDecimal totalT;

    @Schema(description = "热泵减碳量（tCO2）")
    private BigDecimal heatPumpT;

    @Schema(description = "电锅炉减碳量（tCO2）")
    private BigDecimal boilerT;

    @Schema(description = "管网减碳量（tCO2）")
    private BigDecimal pipeT;
}
