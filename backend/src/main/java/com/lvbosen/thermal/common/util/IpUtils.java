package com.lvbosen.thermal.common.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 请求来源信息提取工具。
 */
public final class IpUtils {

    private static final String UNKNOWN = "unknown";

    private static final String[] IP_HEADERS = {
            "X-Forwarded-For",
            "X-Real-IP",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR"
    };

    private IpUtils() {
    }

    /**
     * 依次检查常见代理头，取第一个合法地址。
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN;
        }
        for (String header : IP_HEADERS) {
            String value = request.getHeader(header);
            if (value != null && !value.isBlank() && !UNKNOWN.equalsIgnoreCase(value)) {
                int commaIndex = value.indexOf(',');
                return (commaIndex > 0 ? value.substring(0, commaIndex) : value).trim();
            }
        }
        String remoteAddr = request.getRemoteAddr();
        return remoteAddr == null ? UNKNOWN : remoteAddr;
    }

    public static String getUserAgent(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN;
        }
        String userAgent = request.getHeader("User-Agent");
        return userAgent == null ? UNKNOWN : userAgent;
    }
}
