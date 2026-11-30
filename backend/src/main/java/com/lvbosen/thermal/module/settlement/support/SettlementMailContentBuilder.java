package com.lvbosen.thermal.module.settlement.support;

import com.lvbosen.thermal.module.settlement.vo.SettlementBoilerTierVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementHeatPumpTierVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPriceDayVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 结算单邮件正文渲染。
 *
 * <p>服务端没有 PDF 生成能力，邮件以 HTML 正文推送整份单据（抬头、汇总、三张计算表与
 * 逐日电价备注），内容来自生成时固化的快照。样式使用内联 CSS，避免邮件客户端丢弃
 * 外部样式表；所有文本都做 HTML 转义。</p>
 */
public final class SettlementMailContentBuilder {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private static final String BORDER = "border:1px solid #d0d5dd;border-collapse:collapse;";

    private static final String CELL = "padding:6px 8px;font-size:12px;text-align:center;" + BORDER;

    private static final String HEADER_CELL = "padding:6px 8px;font-size:12px;text-align:center;"
            + "background:#f7f8fa;font-weight:600;" + BORDER;

    private SettlementMailContentBuilder() {
    }

    public static String build(SettlementPreviewVO sheet) {
        StringBuilder html = new StringBuilder(4096);
        html.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\">")
                .append("<title>").append(escape(sheet.getSheetTitle())).append("</title></head>")
                .append("<body style=\"margin:0;padding:24px;background:#f5f6f8;")
                .append("font-family:'Microsoft YaHei',Arial,sans-serif;color:#1d2939;\">")
                .append("<div style=\"max-width:960px;margin:0 auto;padding:24px 28px;")
                .append("background:#fff;border:1px solid #d0d5dd;\">");

        html.append("<p style=\"margin:0;text-align:center;font-size:13px;color:#667085;\">")
                .append(escape(sheet.getProjectName())).append("</p>")
                .append("<h1 style=\"margin:8px 0 16px;text-align:center;font-size:22px;")
                .append("letter-spacing:4px;\">").append(escape(sheet.getSheetTitle())).append("</h1>")
                .append("<p style=\"display:flex;justify-content:space-between;margin:0 0 12px;")
                .append("font-size:12px;color:#667085;\"><span>单据编号：")
                .append(escape(sheet.getSettlementNo())).append("</span><span>结算周期：")
                .append(escape(sheet.getPeriodLabel())).append("</span></p>");

        appendSummary(html, sheet);
        appendHeatPump(html, sheet);
        appendBoiler(html, sheet);
        appendPipe(html, sheet);
        appendNotes(html, sheet);

        html.append("<p style=\"margin:16px 0 0;font-size:11px;color:#98a2b3;\">")
                .append("本邮件由系统按正式结算单快照生成，金额以系统单据为准。</p>")
                .append("</div></body></html>");
        return html.toString();
    }

    private static void appendSummary(StringBuilder html, SettlementPreviewVO sheet) {
        html.append("<table style=\"width:100%;").append(BORDER).append("margin-bottom:14px;\"><tr>");
        for (String title : new String[]{"项目总收益", "【立民】分享", "【绿执行】分享",
                "总节约标煤", "总减排量"}) {
            html.append("<th style=\"").append(HEADER_CELL).append("\">").append(title).append("</th>");
        }
        html.append("</tr><tr>");
        html.append(cell(scale(sheet.getSummary().getTotalIncome(), 2) + " 元", true));
        html.append(cell(scale(sheet.getSummary().getOwnerShare(), 2) + " 元", true));
        html.append(cell(scale(sheet.getSummary().getInvestorShare(), 2) + " 元", true));
        html.append(cell(scale(sheet.getSummary().getTotalSavingTce(), 2) + " tce", true));
        html.append(cell(scale(sheet.getSummary().getTotalReductionTco2(), 2) + " t", true));
        html.append("</tr></table>");
    }

    private static void appendHeatPump(StringBuilder html, SettlementPreviewVO sheet) {
        html.append("<table style=\"width:100%;").append(BORDER).append("margin-bottom:14px;\">")
                .append("<caption style=\"padding:7px 8px;font-size:12px;font-weight:600;")
                .append("background:#f7f8fa;text-align:left;").append(BORDER).append("\">")
                .append("热泵系统节费计算（").append(escape(sheet.getHeatPump().getAreaScope()))
                .append(" 区）</caption><tr>");
        for (String title : new String[]{"供应热量（GJ）", "时段", "热泵用电量（kWh）",
                "水泵用电量（kWh）", "电费（元）"}) {
            html.append("<th style=\"").append(HEADER_CELL).append("\">").append(title).append("</th>");
        }
        html.append("</tr>");
        for (SettlementHeatPumpTierVO row : sheet.getHeatPump().getRows()) {
            html.append("<tr>");
            html.append(cell("TOTAL".equals(row.getTier())
                    ? scale(sheet.getHeatPump().getHeatSupplyGj(), 2) : "", false));
            html.append(cell(escape(row.getTierLabel()), false));
            html.append(cell(scale(row.getHeatPumpEnergy(), 2), false));
            html.append(cell(scale(row.getPumpEnergy(), 2), false));
            html.append(cell(scale(row.getFee(), 2), false));
            html.append("</tr>");
        }
        html.append("</table>");
        note(html, sheet.getHeatPump().getFormulaDesc());
    }

    private static void appendBoiler(StringBuilder html, SettlementPreviewVO sheet) {
        html.append("<table style=\"width:100%;").append(BORDER).append("margin-bottom:14px;\">")
                .append("<caption style=\"padding:7px 8px;font-size:12px;font-weight:600;")
                .append("background:#f7f8fa;text-align:left;").append(BORDER).append("\">")
                .append("电锅炉系统节费计算（").append(escape(sheet.getBoiler().getAreaScope()))
                .append(" 区）</caption><tr>");
        for (String title : new String[]{"锅炉蒸汽产量（t）", "时段", "用电量（kWh）", "电费（元）"}) {
            html.append("<th style=\"").append(HEADER_CELL).append("\">").append(title).append("</th>");
        }
        html.append("</tr>");
        for (SettlementBoilerTierVO row : sheet.getBoiler().getRows()) {
            html.append("<tr>");
            html.append(cell("TOTAL".equals(row.getTier())
                    ? scale(sheet.getBoiler().getSteamOutputT(), 2) : "", false));
            html.append(cell(escape(row.getTierLabel()), false));
            html.append(cell(scale(row.getEnergy(), 2), false));
            html.append(cell(scale(row.getFee(), 2), false));
            html.append("</tr>");
        }
        html.append("</table>");
        note(html, sheet.getBoiler().getCoefficientDesc());
        note(html, sheet.getBoiler().getFormulaDesc());
    }

    private static void appendPipe(StringBuilder html, SettlementPreviewVO sheet) {
        html.append("<table style=\"width:100%;").append(BORDER).append("margin-bottom:14px;\">")
                .append("<caption style=\"padding:7px 8px;font-size:12px;font-weight:600;")
                .append("background:#f7f8fa;text-align:left;").append(BORDER).append("\">")
                .append("管网系统节费计算（").append(escape(sheet.getPipe().getAreaScope()))
                .append(" 区）</caption><tr>");
        for (String title : new String[]{"生产蒸汽量（t）", "使用蒸汽量（t）", "改造前损耗比例",
                "改造后损耗比例", "节约汽量（t）", "节费收益（元）"}) {
            html.append("<th style=\"").append(HEADER_CELL).append("\">").append(title).append("</th>");
        }
        html.append("</tr><tr>")
                .append(cell(scale(sheet.getPipe().getProducedSteamT(), 2), false))
                .append(cell(scale(sheet.getPipe().getUsedSteamT(), 2), false))
                .append(cell(percent(sheet.getPipe().getLossBefore()), false))
                .append(cell(percent(sheet.getPipe().getLossAfter()), false))
                .append(cell(scale(sheet.getPipe().getSavedSteamT(), 2), false))
                .append(cell(scale(sheet.getPipe().getSavingIncome(), 2), false))
                .append("</tr></table>");
        note(html, sheet.getPipe().getFormulaDesc());
    }

    private static void appendNotes(StringBuilder html, SettlementPreviewVO sheet) {
        html.append("<div style=\"margin-top:16px;padding:10px 14px;font-size:11px;line-height:1.9;")
                .append("color:#667085;border:1px dashed #d0d5dd;\">")
                .append("<p style=\"margin:0 0 4px;font-weight:600;color:#1d2939;\">备注说明：</p>")
                .append("<p style=\"margin:0;\">1. 本页电价及说明</p>");
        for (SettlementPriceDayVO day : sheet.getPriceNotes()) {
            html.append("<p style=\"margin:0;\">[").append(formatDate(day.getDate()))
                    .append("] 尖时：").append(scale(day.getSharpPrice(), 4))
                    .append(" 元，峰时：").append(scale(day.getPeakPrice(), 4))
                    .append(" 元，平时：").append(scale(day.getFlatPrice(), 4))
                    .append(" 元，谷时：").append(scale(day.getValleyPrice(), 4))
                    .append(" 元，深谷时：").append(scale(day.getDeepValleyPrice(), 4))
                    .append(" 元</p>");
        }
        html.append("<p style=\"margin:0;\">2. 电费按日匹配生效日期不晚于当日的电价版本；")
                .append("结算周期内任一天缺少生效电价或日计量数据时整单拒绝。</p></div>");
    }

    private static String cell(String value, boolean strong) {
        return "<td style=\"" + CELL + (strong ? "font-size:15px;font-weight:600;" : "")
                + "\">" + value + "</td>";
    }

    private static void note(StringBuilder html, String text) {
        html.append("<p style=\"margin:-8px 0 14px;font-size:11px;line-height:1.8;color:#667085;\">")
                .append(escape(text)).append("</p>");
    }

    private static String percent(BigDecimal ratio) {
        return scale(ratio == null ? BigDecimal.ZERO : ratio.movePointRight(2), 2) + "%";
    }

    private static String scale(BigDecimal value, int digits) {
        return (value == null ? BigDecimal.ZERO : value)
                .setScale(digits, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "—" : date.format(DATE_FORMAT);
    }

    private static String escape(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value);
    }
}
