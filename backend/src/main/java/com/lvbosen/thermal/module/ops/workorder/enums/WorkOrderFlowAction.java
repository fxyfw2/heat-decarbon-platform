package com.lvbosen.thermal.module.ops.workorder.enums;

import lombok.Getter;

/**
 * 工单流转动作，取值与 {@code ops_work_order_flow.action} 一致。
 * <p>PROCESS 只记录实际开工时间，不改变状态；其余动作推进或退回状态。</p>
 */
@Getter
public enum WorkOrderFlowAction {

    CREATE("创建工单"),
    ACCEPT("接单"),
    PROCESS("开始处理"),
    SUBMIT("提交验收"),
    CLOSE("验收闭环"),
    REJECT("验收退回");

    private final String label;

    WorkOrderFlowAction(String label) {
        this.label = label;
    }

    /**
     * 按枚举编码取中文标签；空值返回空串，未知编码原样返回。
     */
    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (WorkOrderFlowAction action : values()) {
            if (action.name().equals(code)) {
                return action.label;
            }
        }
        return code;
    }
}
