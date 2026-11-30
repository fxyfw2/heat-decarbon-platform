package com.lvbosen.thermal.common.security;

/**
 * 安全相关常量：无需认证即可访问的路径，供过滤器链与 JWT 过滤器共用。
 */
public final class SecurityConstants {

    /**
     * 公开访问路径（Ant 风格）。
     * <p>登录与健康检查必须匿名可达；OpenAPI 文档仅用于开发与静态审查，生产应由网关关闭。</p>
     */
    public static final String[] PUBLIC_ENDPOINTS = {
            "/api/v1/auth/login",
            "/api/v1/health",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/webjars/**"
    };

    private SecurityConstants() {
    }
}
