package com.lvbosen.thermal.module.ops.workorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 维保工单看板查询条件。
 */
@Data
@Schema(description = "维保工单看板查询条件")
public class WorkOrderQuery {

    @Schema(description = "来源：MANUAL / HEALTH_WARNING / ALARM_CONVERT；空表示全部", example = "MANUAL")
    private String source;
}
