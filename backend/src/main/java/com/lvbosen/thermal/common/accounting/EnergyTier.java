package com.lvbosen.thermal.common.accounting;

import lombok.Getter;

/**
 * 分时电价档位，与 ADR-0003 的固定时段口径一致。
 *
 * <p>{@link #TOTAL} 只用于单据表格的合计行，不参与电量归集。</p>
 */
@Getter
public enum EnergyTier {

    SHARP("尖时"),

    PEAK("峰时"),

    FLAT("平时"),

    VALLEY("谷时"),

    DEEP_VALLEY("深谷时"),

    TOTAL("总计");

    private final String label;

    EnergyTier(String label) {
        this.label = label;
    }
}
