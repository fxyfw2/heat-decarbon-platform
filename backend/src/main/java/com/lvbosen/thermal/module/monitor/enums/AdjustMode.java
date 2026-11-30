package com.lvbosen.thermal.module.monitor.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 调节模式：自动或 AI 模式下的优化目标档位。
 */
@Getter
@RequiredArgsConstructor
public enum AdjustMode {

    ECONOMY("经济模式"),
    CARBON("碳模式");

    private final String label;
}
