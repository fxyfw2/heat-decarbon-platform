package com.lvbosen.thermal.module.ops.health.enums;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * 健康分展示分级，与设计文档“绿≥85、黄 70-85、红&lt;70”一致。
 *
 * <p>低分阈值可配置：低于阈值为红色，阈值至 85 为黄色，85 及以上为绿色。
 * 若阈值高于 85，则红色优先，黄色区间为空。</p>
 */
@Getter
public enum HealthBand {

    GREEN("健康"),
    YELLOW("关注"),
    RED("预警");

    private final String label;

    HealthBand(String label) {
        this.label = label;
    }

    public static HealthBand of(BigDecimal score, BigDecimal lowScoreThreshold) {
        if (score == null) {
            return RED;
        }
        if (score.compareTo(lowScoreThreshold) < 0) {
            return RED;
        }
        if (score.compareTo(BigDecimal.valueOf(85)) < 0) {
            return YELLOW;
        }
        return GREEN;
    }

    public static String labelOf(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        for (HealthBand band : values()) {
            if (band.name().equals(code)) {
                return band.label;
            }
        }
        return code;
    }
}
