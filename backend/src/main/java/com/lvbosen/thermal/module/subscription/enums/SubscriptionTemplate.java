package com.lvbosen.thermal.module.subscription.enums;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 报表模板：与 {@code msg_subscription.template_code} 的取值一一对应。
 *
 * <p>模板只决定报表取数与版面，不决定发送周期；模板对应的数据源见
 * {@code SubscriptionReportServiceImpl}。</p>
 */
@Getter
@RequiredArgsConstructor
public enum SubscriptionTemplate {

    OVERVIEW("运行总览"),
    STEAM("供汽报表"),
    EFFICIENCY("系统能效"),
    ENERGY_SHARING("分时能耗"),
    CARBON("能效碳排"),
    HEALTH("设备健康");

    private final String label;

    public static SubscriptionTemplate fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择报表模板");
        }
        try {
            return SubscriptionTemplate.valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "报表模板仅支持 " + codes());
        }
    }

    public static String codes() {
        return Arrays.stream(values())
                .map(Enum::name)
                .collect(Collectors.joining(" / "));
    }
}
