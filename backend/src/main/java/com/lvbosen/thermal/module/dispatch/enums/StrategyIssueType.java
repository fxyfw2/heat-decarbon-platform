package com.lvbosen.thermal.module.dispatch.enums;

/**
 * 下发方式：单条确认下发与一键全部下发。
 */
public enum StrategyIssueType {

    SINGLE("单条下发"),

    ALL("一键全部下发");

    private final String label;

    StrategyIssueType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StrategyIssueType of(String code) {
        for (StrategyIssueType type : values()) {
            if (type.name().equals(code)) {
                return type;
            }
        }
        return SINGLE;
    }
}
