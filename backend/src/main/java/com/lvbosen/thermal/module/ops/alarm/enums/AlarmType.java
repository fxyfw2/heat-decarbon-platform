package com.lvbosen.thermal.module.ops.alarm.enums;

import lombok.Getter;

/**
 * 告警类型，取值与 {@code ops_alarm.alarm_type} 一致。
 */
@Getter
public enum AlarmType {

    THRESHOLD("阈值管理"),
    STATE("状态管理"),
    COMMUNICATION("通讯异常"),
    SYSTEM("系统告警");

    private final String label;

    AlarmType(String label) {
        this.label = label;
    }

    /**
     * 按枚举编码取中文标签；未知或空值原样返回，避免历史脏数据导致展示失败。
     */
    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (AlarmType type : values()) {
            if (type.name().equals(code)) {
                return type.label;
            }
        }
        return code;
    }
}
