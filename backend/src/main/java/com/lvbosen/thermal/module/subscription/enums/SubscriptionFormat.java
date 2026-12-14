package com.lvbosen.thermal.module.subscription.enums;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 报表格式：PDF 与 Excel。
 *
 * <p>服务端没有 PDF 生成能力（ADR-0008、ADR-0009），PDF 订阅以 HTML 正文投递；
 * Excel 订阅在正文之外附加由 EasyExcel 生成的 xlsx。</p>
 */
@Getter
@RequiredArgsConstructor
public enum SubscriptionFormat {

    PDF("PDF"),
    EXCEL("Excel");

    private final String label;

    public static SubscriptionFormat fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择报表格式");
        }
        try {
            return SubscriptionFormat.valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "报表格式仅支持 " + codes());
        }
    }

    public static String codes() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.joining(" / "));
    }
}
