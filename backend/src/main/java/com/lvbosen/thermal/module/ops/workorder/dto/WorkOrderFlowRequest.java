package com.lvbosen.thermal.module.ops.workorder.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 工单流转备注；接单与开始处理可省略，提交验收与验收闭环选填，退回必填。
 */
@Data
@Schema(description = "工单流转备注")
public class WorkOrderFlowRequest {

    @Size(max = 500, message = "流转备注不能超过 500 个字符")
    @Schema(description = "备注/处理说明/验收意见/退回原因", example = "已更换轴承并复测振动")
    private String remark;
}
