package com.lvbosen.thermal.module.monitor.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 运行模式：控制权归属的三选一状态，与 GLOSSARY 的「运行模式」定义一致。
 */
@Getter
@RequiredArgsConstructor
public enum RunMode {

    AI("AI 模式"),
    AUTO("自动模式"),
    MANUAL("手动模式");

    private final String label;
}
