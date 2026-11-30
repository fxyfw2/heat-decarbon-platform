package com.lvbosen.thermal.module.ops.alarm.enums;

import lombok.Getter;

/**
 * 告警级别，取值与 {@code ops_alarm.alarm_level} 一致。
 */
@Getter
public enum AlarmLevel {

    CRITICAL("严重"),
    MAJOR("重要"),
    MINOR("次要"),
    INFO("提示");

    private final String label;

    AlarmLevel(String label) {
        this.label = label;
    }

    /**
     * 按枚举编码取中文标签；未知或空值原样返回。
     */
    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (AlarmLevel level : values()) {
            if (level.name().equals(code)) {
                return level.label;
            }
        }
        return code;
    }
}
