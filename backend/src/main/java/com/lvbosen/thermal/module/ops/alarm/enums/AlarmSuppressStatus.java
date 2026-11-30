package com.lvbosen.thermal.module.ops.alarm.enums;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 告警抑制状态，取值与 {@code ops_alarm_suppress.status} 一致。
 *
 * <p>库内只保存 ACTIVE / CANCELLED；列表展示时按生效期实时推导，
 * 尚未到达生效开始时间的记录显示为“待生效”，已过结束时间的显示为“已过期”，均不落库。</p>
 */
@Getter
public enum AlarmSuppressStatus {

    ACTIVE("生效中"),
    EXPIRED("已过期"),
    CANCELLED("已取消");

    private final String label;

    AlarmSuppressStatus(String label) {
        this.label = label;
    }

    /**
     * 结合库内状态与生效期推导展示状态。
     */
    public static String labelOf(String storedStatus, LocalDateTime start, LocalDateTime end,
                                 LocalDateTime now) {
        if (CANCELLED.name().equals(storedStatus)) {
            return CANCELLED.label;
        }
        if (EXPIRED.name().equals(storedStatus)) {
            return EXPIRED.label;
        }
        if (start != null && now.isBefore(start)) {
            return "待生效";
        }
        if (end != null && now.isAfter(end)) {
            return EXPIRED.label;
        }
        return ACTIVE.label;
    }

    /**
     * 是否仍可取消：库内为生效中且尚未过期（含尚未开始生效的预约抑制）。
     */
    public static boolean cancellable(String storedStatus, LocalDateTime end, LocalDateTime now) {
        return ACTIVE.name().equals(storedStatus) && (end == null || !now.isAfter(end));
    }
}
