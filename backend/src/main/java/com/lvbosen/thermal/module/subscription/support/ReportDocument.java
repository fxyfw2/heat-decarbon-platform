package com.lvbosen.thermal.module.subscription.support;

import java.util.List;

/**
 * 报表文档：标题、区间、汇总项与明细表，邮件正文与 Excel 附件共用同一份结构。
 *
 * @param title       报表标题
 * @param periodLabel 取数区间文案
 * @param summary     汇总项（指标名与已格式化的值）
 * @param head        明细表头
 * @param rows        明细行，单元格为已格式化的字符串
 * @param note        表下说明，可为 {@code null}
 */
public record ReportDocument(String title, String periodLabel, List<ReportItem> summary,
                             List<String> head, List<List<String>> rows, String note) {

    public ReportDocument {
        summary = List.copyOf(summary);
        head = List.copyOf(head);
        rows = rows.stream().map(List::copyOf).toList();
    }

    /**
     * 汇总项：指标名与值。
     */
    public record ReportItem(String label, String value) {
    }
}
