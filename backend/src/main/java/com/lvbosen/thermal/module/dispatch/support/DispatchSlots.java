package com.lvbosen.thermal.module.dispatch.support;

import java.time.LocalTime;

/**
 * 96 点时点与曲线下标的换算，预测生成、指标与图表共用。
 */
public final class DispatchSlots {

    /**
     * 每小时 4 个 15 分钟时点。
     */
    public static final int SLOTS_PER_HOUR = 4;

    private DispatchSlots() {
    }

    /**
     * 时点转 0-95 下标；不足一刻钟的秒数忽略，超出范围返回 -1。
     */
    public static int indexOf(LocalTime time) {
        int slot = time.getHour() * SLOTS_PER_HOUR + time.getMinute() / DispatchConstants.SLOT_MINUTES;
        return slot >= 0 && slot < DispatchConstants.SLOTS_PER_DAY ? slot : -1;
    }

    /**
     * 下标转时点。
     */
    public static LocalTime timeOf(int slot) {
        return LocalTime.of(slot / SLOTS_PER_HOUR, (slot % SLOTS_PER_HOUR) * DispatchConstants.SLOT_MINUTES);
    }

    /**
     * 下标转 HH:mm 标签。
     */
    public static String labelOf(int slot) {
        return String.format("%02d:%02d", slot / SLOTS_PER_HOUR,
                (slot % SLOTS_PER_HOUR) * DispatchConstants.SLOT_MINUTES);
    }
}
