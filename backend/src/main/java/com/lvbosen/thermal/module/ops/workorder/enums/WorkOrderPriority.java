package com.lvbosen.thermal.module.ops.workorder.enums;

import lombok.Getter;

/**
 * 工单优先级，取值与 {@code ops_work_order.priority} 一致。
 */
@Getter
public enum WorkOrderPriority {

    HIGH("高"),
    NORMAL("中"),
    LOW("低");

    private final String label;

    WorkOrderPriority(String label) {
        this.label = label;
    }

    /**
     * 按枚举编码取中文标签；未知或空值原样返回。
     */
    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (WorkOrderPriority priority : values()) {
            if (priority.name().equals(code)) {
                return priority.label;
            }
        }
        return code;
    }
}
