package com.lvbosen.thermal.module.subscription.support;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;

import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * 订阅报表 Excel 附件生成：首页为汇总项，次页为明细表，内容与邮件正文同源。
 *
 * <p>报表在内存中生成并随信发送，不落盘；生成失败按系统错误返回，由发送服务记录为失败。</p>
 */
public final class ReportExcelWriter {

    public static final String CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final String SUMMARY_SHEET = "汇总";

    private static final String DETAIL_SHEET = "明细";

    private static final int SHEET_NAME_MAX_LENGTH = 31;

    private ReportExcelWriter() {
    }

    public static byte[] toBytes(ReportDocument document) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ExcelWriter writer = EasyExcel.write(out).build();
            try {
                if (!document.summary().isEmpty()) {
                    WriteSheet summarySheet = EasyExcel.writerSheet(0, SUMMARY_SHEET)
                            .head(List.of(List.of("指标"), List.of("数值")))
                            .build();
                    writer.write(summaryRows(document), summarySheet);
                }
                WriteSheet detailSheet = EasyExcel.writerSheet(document.summary().isEmpty() ? 0 : 1,
                                DETAIL_SHEET)
                        .head(document.head().stream().map(List::of).toList())
                        .build();
                writer.write(document.rows(), detailSheet);
            } finally {
                writer.finish();
            }
            return out.toByteArray();
        } catch (Exception ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "报表生成失败，请稍后重试");
        }
    }

    /**
     * 附件文件名：模板名 + 取数区间，去除文件系统敏感字符。
     */
    public static String fileName(ReportDocument document) {
        return sanitize(document.title()) + "-" + sanitize(document.periodLabel()) + ".xlsx";
    }

    private static List<List<String>> summaryRows(ReportDocument document) {
        return document.summary().stream()
                .map(item -> List.of(item.label(), item.value()))
                .toList();
    }

    private static String sanitize(String value) {
        String cleaned = value == null ? "" : value.replaceAll("[\\\\/:*?\"<>|]", " ").trim();
        if (cleaned.isEmpty()) {
            cleaned = "报表";
        }
        return cleaned.length() > SHEET_NAME_MAX_LENGTH
                ? cleaned.substring(0, SHEET_NAME_MAX_LENGTH)
                : cleaned;
    }
}
