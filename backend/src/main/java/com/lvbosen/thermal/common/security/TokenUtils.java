package com.lvbosen.thermal.common.security;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 从请求头提取 Bearer 令牌，供认证过滤器与登出接口共用。
 */
public final class TokenUtils {

    private static final String BEARER_PREFIX = "Bearer ";

    private TokenUtils() {
    }

    public static String resolveBearerToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null
                || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return null;
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }
}
