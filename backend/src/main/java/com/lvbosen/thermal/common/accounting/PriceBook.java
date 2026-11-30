package com.lvbosen.thermal.common.accounting;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 电价版本簿：按月份分组，取生效日期不晚于指定日期的最近一版。
 *
 * <p>当月没有配置、或当月所有版本都晚于该日时返回 {@code null}，由调用方决定兜底
 * （总览按 0 电费并告警，结算试算直接拒绝）。不能用尚未生效的版本代替当期价格。</p>
 */
public final class PriceBook {

    private final Map<YearMonth, List<PriceVersionRow>> versions;

    private PriceBook(Map<YearMonth, List<PriceVersionRow>> versions) {
        this.versions = versions;
    }

    public static PriceBook of(List<PriceVersionRow> rows) {
        Map<YearMonth, List<PriceVersionRow>> grouped = new HashMap<>();
        for (PriceVersionRow row : rows) {
            grouped.computeIfAbsent(YearMonth.parse(row.getPriceMonth()), key -> new ArrayList<>()).add(row);
        }
        grouped.values().forEach(list -> list.sort(
                Comparator.comparing(PriceVersionRow::getEffectiveDate)));
        return new PriceBook(grouped);
    }

    public PriceVersionRow priceOn(LocalDate date) {
        List<PriceVersionRow> list = versions.get(YearMonth.from(date));
        if (list == null || list.isEmpty()) {
            return null;
        }
        PriceVersionRow selected = null;
        for (PriceVersionRow version : list) {
            if (version.getEffectiveDate().isAfter(date)) {
                break;
            }
            selected = version;
        }
        return selected;
    }
}
