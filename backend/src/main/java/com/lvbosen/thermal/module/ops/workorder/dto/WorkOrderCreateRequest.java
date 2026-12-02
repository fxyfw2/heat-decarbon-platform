package com.lvbosen.thermal.module.ops.workorder.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 手动建单入参。来源固定为手动，健康预警与告警转工单由对应功能生成。
 */
@Data
@Schema(description = "手动建单入参")
public class WorkOrderCreateRequest {

    @NotNull(message = "请选择设备")
    @Schema(description = "设备 ID", example = "8")
    private Long deviceId;

    @NotBlank(message = "工单标题不能为空")
    @Size(max = 100, message = "工单标题不能超过 100 个字符")
    @Schema(description = "工单标题", example = "高温热泵机组 换热器清洗")
    private String title;

    @NotBlank(message = "故障或维保描述不能为空")
    @Size(max = 1000, message = "故障或维保描述不能超过 1000 个字符")
    @Schema(description = "故障或维保描述", example = "COP 衰减超限，清洗换热器并复测")
    private String description;

    @NotBlank(message = "负责人不能为空")
    @Size(max = 50, message = "负责人不能超过 50 个字符")
    @Schema(description = "负责人", example = "张伟")
    private String assignee;

    @Schema(description = "优先级：HIGH / NORMAL / LOW，缺省 NORMAL", example = "NORMAL")
    private String priority;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "要求完成时间", example = "2026-12-05 18:00:00")
    private LocalDateTime deadline;
}
