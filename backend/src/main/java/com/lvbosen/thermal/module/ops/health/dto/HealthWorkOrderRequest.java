package com.lvbosen.thermal.module.ops.health.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 低分设备一键转“健康预警”工单的入参。
 *
 * <p>工单标题、描述与来源由服务端根据最新健康评估生成，前端只提交处理人与时限，
 * 避免伪造评分或来源。</p>
 */
@Data
@Schema(description = "健康预警转工单入参")
public class HealthWorkOrderRequest {

    @NotBlank(message = "负责人不能为空")
    @Size(max = 50, message = "负责人不能超过 50 个字符")
    @Schema(description = "负责人", example = "张伟")
    private String assignee;

    @Schema(description = "优先级：HIGH / NORMAL / LOW，缺省 HIGH", example = "HIGH")
    private String priority;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "要求完成时间，选填且必须晚于当前时间", example = "2026-12-10 18:00:00")
    private LocalDateTime deadline;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    @Schema(description = "流转备注", example = "健康分持续下降，优先安排检修")
    private String remark;
}
