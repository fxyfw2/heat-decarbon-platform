package com.lvbosen.thermal.module.subscription.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 发送触发方式：立即发送与定时扫描，仅用于审计描述。
 */
@Getter
@RequiredArgsConstructor
public enum SendTrigger {

    MANUAL("立即发送"),
    SCHEDULED("定时发送");

    private final String label;
}
