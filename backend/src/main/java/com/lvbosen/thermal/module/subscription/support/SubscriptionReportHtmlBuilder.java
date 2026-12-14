package com.lvbosen.thermal.module.subscription.support;

import org.springframework.web.util.HtmlUtils;

import java.util.List;

/**
 * 订阅报表邮件正文渲染。
 *
 * <p>与结算单邮件一致使用内联 CSS 与 HTML 转义，不依赖外部样式表；Excel 订阅在正文之外
 * 另附 xlsx，PDF 订阅因服务端没有 PDF 能力（ADR-0008、ADR-0009）以 HTML 正文投递。</p>
 */
public final class SubscriptionReportHtmlBuilder {

    private static final String BORDER = "border:1px solid #d0d5dd;border-collapse:collapse;";

    private static final String CELL = "padding:6px 8px;font-size:12px;text-align:center;" + BORDER;

    private static final String HEADER_CELL = "padding:6px 8px;font-size:12px;text-align:center;"
            + "background:#f7f8fa;font-weight:600;" + BORDER;

    private SubscriptionReportHtmlBuilder() {
    }

    public static String build(ReportDocument document, String subscriptionName) {
        StringBuilder html = new StringBuilder(4096);
        html.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>")
                .append(escape(document.title())).append("</title></head>")
                .append("<body style=\"margin:0;padding:24px;background:#f5f6f8;")
                .append("font-family:'Microsoft YaHei',Arial,sans-serif;color:#1d2939;\">")
                .append("<div style=\"max-width:960px;margin:0 auto;padding:24px 28px;")
                .append("background:#fff;border:1px solid #d0d5dd;\">")
                .append("<p style=\"margin:0;text-align:center;font-size:13px;color:#667085;\">")
                .append("报表订阅</p>")
                .append("<h1 style=\"margin:8px 0 16px;text-align:center;font-size:22px;")
                .append("letter-spacing:2px;\">").append(escape(document.title())).append("</h1>")
                .append("<p style=\"display:flex;justify-content:space-between;margin:0 0 12px;")
                .append("font-size:12px;color:#667085;\"><span>订阅名称：")
                .append(escape(subscriptionName)).append("</span><span>取数区间：")
                .append(escape(document.periodLabel())).append("</span></p>");

        appendSummary(html, document.summary());
        appendDetail(html, document);

        if (document.note() != null && !document.note().isBlank()) {
            html.append("<p style=\"margin:12px 0 0;font-size:11px;color:#667085;\">")
                    .append(escape(document.note())).append("</p>");
        }
        html.append("<p style=\"margin:16px 0 0;font-size:11px;color:#98a2b3;\">")
                .append("本邮件由能效碳排平台按订阅配置自动生成，数据口径与对应页面一致。</p>")
                .append("</div></body></html>");
        return html.toString();
    }

    private static void appendSummary(StringBuilder html, List<ReportDocument.ReportItem> summary) {
        if (summary.isEmpty()) {
            return;
        }
        html.append("<table style=\"width:100%;").append(BORDER).append("margin-bottom:14px;\"><tr>");
        for (ReportDocument.ReportItem item : summary) {
            html.append("<th style=\"").append(HEADER_CELL).append("\">")
                    .append(escape(item.label())).append("</th>");
        }
        html.append("</tr><tr>");
        for (ReportDocument.ReportItem item : summary) {
            html.append("<td style=\"").append(CELL).append("font-size:14px;\">")
                    .append(escape(item.value())).append("</td>");
        }
        html.append("</tr></table>");
    }

    private static void appendDetail(StringBuilder html, ReportDocument document) {
        html.append("<table style=\"width:100%;").append(BORDER).append("\"><tr>");
        for (String title : document.head()) {
            html.append("<th style=\"").append(HEADER_CELL).append("\">")
                    .append(escape(title)).append("</th>");
        }
        html.append("</tr>");
        if (document.rows().isEmpty()) {
            html.append("<tr><td style=\"").append(CELL)
                    .append("\" colspan=\"").append(Math.max(document.head().size(), 1))
                    .append("\">该区间暂无数据</td></tr>");
        } else {
            for (List<String> row : document.rows()) {
                html.append("<tr>");
                for (String cell : row) {
                    html.append("<td style=\"").append(CELL).append("\">")
                            .append(escape(cell)).append("</td>");
                }
                html.append("</tr>");
            }
        }
        html.append("</table>");
    }

    private static String escape(String value) {
        return HtmlUtils.htmlEscape(value == null ? "" : value);
    }
}
