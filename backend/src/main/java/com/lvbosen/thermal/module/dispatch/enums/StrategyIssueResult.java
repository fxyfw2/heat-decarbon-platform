package com.lvbosen.thermal.module.dispatch.enums;

/**
 * 下发执行结果；控制服务未接入时统一记录为成功，等待执行回执。
 */
public enum StrategyIssueResult {

    SUCCESS("下发成功"),

    FAIL("下发失败");

    private final String label;

    StrategyIssueResult(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StrategyIssueResult of(String code) {
        for (StrategyIssueResult result : values()) {
            if (result.name().equals(code)) {
                return result;
            }
        }
        return FAIL;
    }
}
