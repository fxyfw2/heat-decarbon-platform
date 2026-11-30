package com.lvbosen.thermal.module.ops.alarm.enums;

import lombok.Getter;

/**
 * 告警状态，取值与 {@code ops_alarm.status} 一致。
 */
@Getter
public enum AlarmStatus {

    UNHANDLED("未处理"),
    PROCESSING("处理中"),
    HANDLED("已处理"),
    IGNORED("已忽略");

    private final String label;

    AlarmStatus(String label) {
        this.label = label;
    }

    /**
     * 按枚举编码取中文标签；未知或空值原样返回。
     */
    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (AlarmStatus status : values()) {
            if (status.name().equals(code)) {
                return status.label;
            }
        }
        return code;
    }
}
