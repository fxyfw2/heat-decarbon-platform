package com.lvbosen.thermal.module.monitor.overview.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 总览节能指标，单位 tce；合计等于三个分项之和。
 */
@Data
@Schema(description = "总览节能指标（tce）")
public class OverviewSavingVO {

    @Schema(description = "合计节能量（tce）")
    private BigDecimal totalTce;

    @Schema(description = "热泵标煤折算（tce）")
    private BigDecimal heatPumpTce;

    @Schema(description = "电锅炉标煤折算（tce）")
    private BigDecimal boilerTce;

    @Schema(description = "管网标煤折算（tce）")
    private BigDecimal pipeTce;
}
