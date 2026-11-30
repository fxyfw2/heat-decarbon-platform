package com.lvbosen.thermal.module.dispatch.enums;

/**
 * 调度策略状态：生成后待人工确认，下发后等待执行回执。
 */
public enum DispatchStrategyStatus {

    PENDING("待确认"),

    ISSUED("已下发"),

    EXECUTED("已执行"),

    CANCELLED("已取消");

    private final String label;

    DispatchStrategyStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static DispatchStrategyStatus of(String code) {
        for (DispatchStrategyStatus status : values()) {
            if (status.name().equals(code)) {
                return status;
            }
        }
        return PENDING;
    }
}
