package com.lvbosen.thermal.module.monitor.overview;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.Locale;

/**
 * 运行总览统计周期：日、月、年。
 * <p>周期以统计锚点日为截止日：日取锚点当天，月取锚点所在自然月月初至锚点，
 * 年取锚点所在自然年年初至锚点。</p>
 */
@Getter
@RequiredArgsConstructor
public enum OverviewPeriod {

    DAY("日"),
    MONTH("月"),
    YEAR("年");

    private final String label;

    public static OverviewPeriod parse(String value) {
        if (value == null || value.isBlank()) {
            return DAY;
        }
        try {
            return OverviewPeriod.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "统计周期仅支持 DAY / MONTH / YEAR");
        }
    }

    /**
     * 返回周期起始日，结束日由调用方取统计锚点日。
     */
    public LocalDate startOf(LocalDate anchor) {
        return switch (this) {
            case DAY -> anchor;
            case MONTH -> anchor.withDayOfMonth(1);
            case YEAR -> anchor.withDayOfYear(1);
        };
    }
}
