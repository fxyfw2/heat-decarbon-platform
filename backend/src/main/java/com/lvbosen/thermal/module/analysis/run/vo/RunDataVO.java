package com.lvbosen.thermal.module.analysis.run.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运行数据列表行；单位见页面表头与字段说明。
 */
@Data
@Schema(description = "运行数据行")
public class RunDataVO {

    @Schema(description = "时间：时粒度到小时，日粒度到日，月粒度到月", example = "2026-08-05")
    private String time;

    @Schema(description = "热泵供应热量（GJ）")
    private BigDecimal heatSupplyGj;

    @Schema(description = "G 区工艺用汽/蒸汽流量（kg）")
    private BigDecimal gAreaFlowKg;

    @Schema(description = "H 区工艺用汽/蒸汽流量（kg）")
    private BigDecimal hAreaFlowKg;

    @Schema(description = "电极蒸汽锅炉蒸汽流量（kg）")
    private BigDecimal boilerFlowKg;

    @Schema(description = "末端蒸汽流量计（kg）")
    private BigDecimal terminalFlowKg;
}
