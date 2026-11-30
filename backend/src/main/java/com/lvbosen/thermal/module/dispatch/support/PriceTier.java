package com.lvbosen.thermal.module.dispatch.support;

import java.time.LocalTime;

/**
 * 分时电价档位与固定时段口径。
 *
 * <p>时段划分与 {@code TimeSharingEnergyMapper} 的聚合口径、ADR-0003 保持一致：
 * 深谷 00:00-03:00；谷 03:00-08:00、23:00-24:00；平 08:00-11:00、15:00-17:00、21:00-23:00；
 * 峰 11:00-15:00、17:00-19:00；尖 19:00-21:00。区间为左闭右开，零点归属深谷。</p>
 */
public enum PriceTier {

    SHARP("尖峰", new int[][]{{19 * 60, 21 * 60}}),

    PEAK("峰段", new int[][]{{11 * 60, 15 * 60}, {17 * 60, 19 * 60}}),

    FLAT("平段", new int[][]{{8 * 60, 11 * 60}, {15 * 60, 17 * 60}, {21 * 60, 23 * 60}}),

    VALLEY("谷段", new int[][]{{3 * 60, 8 * 60}, {23 * 60, 24 * 60}}),

    DEEP_VALLEY("深谷", new int[][]{{0, 3 * 60}});

    private final String label;

    private final int[][] minuteRanges;

    PriceTier(String label, int[][] minuteRanges) {
        this.label = label;
        this.minuteRanges = minuteRanges;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 档位的分钟区间副本，供策略生成按固定时段推导窗口；调用方修改返回值不影响枚举定义。
     */
    public int[][] getMinuteRanges() {
        int[][] copy = new int[minuteRanges.length][];
        for (int i = 0; i < minuteRanges.length; i++) {
            copy[i] = new int[]{minuteRanges[i][0], minuteRanges[i][1]};
        }
        return copy;
    }

    /**
     * 判断档位是否属于可被蓄热替代的高价时段（尖峰与峰段）。
     */
    public boolean isHighPrice() {
        return this == SHARP || this == PEAK;
    }

    /**
     * 按时刻取档位；固定口径覆盖全天，异常时刻回退深谷，避免页面因空档位报错。
     */
    public static PriceTier of(LocalTime time) {
        int minuteOfDay = time.getHour() * 60 + time.getMinute();
        for (PriceTier tier : values()) {
            for (int[] range : tier.minuteRanges) {
                if (minuteOfDay >= range[0] && minuteOfDay < range[1]) {
                    return tier;
                }
            }
        }
        return DEEP_VALLEY;
    }
}
