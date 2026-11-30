package com.lvbosen.thermal.module.monitor.overview.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 总览收益指标，单位万元；合计等于三个分项之和。
 */
@Data
@Schema(description = "总览收益指标（万元）")
public class OverviewRevenueVO {

    @Schema(description = "合计收益（万元）")
    private BigDecimal totalWan;

    @Schema(description = "热泵节能收益（万元）")
    private BigDecimal heatPumpWan;

    @Schema(description = "电锅炉节能收益（万元）")
    private BigDecimal boilerWan;

    @Schema(description = "管网节能收益（万元）")
    private BigDecimal pipeWan;
}
