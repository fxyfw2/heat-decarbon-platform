package com.lvbosen.thermal.module.ops.workorder.enums;

import lombok.Getter;

/**
 * 工单状态，取值与 {@code ops_work_order.status} 一致。
 * <p>生命周期为 待接单 → 处理中 → 待验收 → 已闭环，流转动作由后续工单流转票实现。</p>
 */
@Getter
public enum WorkOrderStatus {

    PENDING("待接单"),
    PROCESSING("处理中"),
    PENDING_ACCEPTANCE("待验收"),
    CLOSED("已闭环");

    private final String label;

    WorkOrderStatus(String label) {
        this.label = label;
    }

    /**
     * 按枚举编码取中文标签；未知或空值原样返回。
     */
    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (WorkOrderStatus status : values()) {
            if (status.name().equals(code)) {
                return status.label;
            }
        }
        return code;
    }
}
