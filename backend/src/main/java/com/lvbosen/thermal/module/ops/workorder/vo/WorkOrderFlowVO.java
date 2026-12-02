package com.lvbosen.thermal.module.ops.workorder.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单流转记录，供详情时间线展示。
 */
@Data
@Schema(description = "工单流转记录")
public class WorkOrderFlowVO {

    @Schema(description = "记录 ID")
    private Long id;

    @Schema(description = "动作编码", example = "ACCEPT")
    private String action;

    @Schema(description = "动作名称", example = "接单")
    private String actionLabel;

    @Schema(description = "原状态编码；创建动作为空", example = "PENDING")
    private String fromStatus;

    @Schema(description = "原状态名称", example = "待接单")
    private String fromStatusLabel;

    @Schema(description = "新状态编码", example = "PROCESSING")
    private String toStatus;

    @Schema(description = "新状态名称", example = "处理中")
    private String toStatusLabel;

    @Schema(description = "操作人姓名", example = "李运维")
    private String operatorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "操作时间")
    private LocalDateTime operateTime;

    @Schema(description = "备注/处理说明/验收意见/退回原因")
    private String remark;
}
