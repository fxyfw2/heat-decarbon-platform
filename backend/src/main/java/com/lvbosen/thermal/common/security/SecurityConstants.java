package com.lvbosen.thermal.common.security;

/**
 * 安全相关常量：无需认证即可访问的路径，供过滤器链与 JWT 过滤器共用。
 */
public final class SecurityConstants {

    /**
     * 公开访问路径（Ant 风格）。
     * <p>登录与健康检查必须匿名可达；OpenAPI 文档仅用于开发与静态审查，生产应由网关关闭；
     * 实时通道的握手请求不携带 Authorization 头，令牌由 {@code RealtimeHandshakeInterceptor}
     * 从查询参数校验，因此过滤器链放行该路径。</p>
     */
    public static final String[] PUBLIC_ENDPOINTS = {
            "/api/v1/auth/login",
            "/api/v1/health",
            "/ws/**",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/webjars/**"
    };

    private SecurityConstants() {
    }
}
