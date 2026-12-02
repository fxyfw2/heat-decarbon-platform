package com.lvbosen.thermal.module.ops.workorder.enums;

import lombok.Getter;

/**
 * 工单来源，取值与 {@code ops_work_order.order_source} 一致。
 * <p>按 {@code GLOSSARY.md} 裁决，三种来源统一为手动、健康预警、告警转工单。</p>
 */
@Getter
public enum WorkOrderSource {

    MANUAL("手动"),
    HEALTH_WARNING("健康预警"),
    ALARM_CONVERT("告警转工单");

    private final String label;

    WorkOrderSource(String label) {
        this.label = label;
    }

    /**
     * 按枚举编码取中文标签；未知或空值原样返回。
     */
    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (WorkOrderSource source : values()) {
            if (source.name().equals(code)) {
                return source.label;
            }
        }
        return code;
    }
}
