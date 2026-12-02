package com.lvbosen.thermal.module.ops.workorder.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 看板工单卡片。
 */
@Data
@Schema(description = "维保工单")
public class WorkOrderVO {

    @Schema(description = "工单 ID")
    private Long id;

    @Schema(description = "工单编号", example = "GD-20261130-001")
    private String orderNo;

    @Schema(description = "设备 ID")
    private Long deviceId;

    @Schema(description = "设备名称", example = "高温热泵机组")
    private String deviceName;

    @Schema(description = "工单标题", example = "高温热泵机组 换热器清洗")
    private String title;

    @Schema(description = "故障或维保描述")
    private String description;

    @Schema(description = "来源编码", example = "MANUAL")
    private String source;

    @Schema(description = "来源名称", example = "手动")
    private String sourceLabel;

    @Schema(description = "状态编码", example = "PENDING")
    private String status;

    @Schema(description = "状态名称", example = "待接单")
    private String statusLabel;

    @Schema(description = "优先级编码", example = "HIGH")
    private String priority;

    @Schema(description = "优先级名称", example = "高")
    private String priorityLabel;

    @Schema(description = "负责人", example = "张伟")
    private String assignee;

    @Schema(description = "创建人姓名", example = "刘洋")
    private String creatorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "要求完成时间")
    private LocalDateTime deadline;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "接单时间")
    private LocalDateTime acceptTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "处理完成时间")
    private LocalDateTime finishTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "闭环时间")
    private LocalDateTime closeTime;

    @Schema(description = "处理耗时（小时）", example = "5.8")
    private BigDecimal costHours;

    @Schema(description = "是否未闭环且已超时", example = "false")
    private boolean overdue;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
