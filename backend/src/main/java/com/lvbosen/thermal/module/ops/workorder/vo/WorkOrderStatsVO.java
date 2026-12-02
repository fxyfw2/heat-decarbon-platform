package com.lvbosen.thermal.module.ops.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 维保工单四项统计。
 */
@Data
@Schema(description = "维保工单统计")
public class WorkOrderStatsVO {

    @Schema(description = "统计月份 yyyy-MM；当前月无工单时回退到最新工单所在月", example = "2026-11")
    private String statMonth;

    @Schema(description = "统计月工单数", example = "26")
    private long monthTotal;

    @Schema(description = "统计月闭环率（%），向下取整", example = "84")
    private int closedRate;

    @Schema(description = "统计月已闭环工单平均处理时长（小时）；无闭环工单时为 null", example = "5.8")
    private BigDecimal avgCostHours;

    @Schema(description = "未闭环超时工单数", example = "2")
    private long overdueCount;
}
