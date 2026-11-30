package com.lvbosen.thermal.common.realtime;

import com.lvbosen.thermal.common.security.JwtTokenProvider;
import com.lvbosen.thermal.common.security.TokenBlacklist;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * 实时通道握手拦截器：浏览器无法为 WebSocket 设置请求头，令牌经查询参数传递并在此校验。
 * <p>校验内容包括签名、签发方、有效期与登出黑名单；任一不通过均拒绝握手。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RealtimeHandshakeInterceptor implements HandshakeInterceptor {

    /**
     * 握手通过后写入会话属性的用户名，供日志与后续按用户推送使用。
     */
    public static final String ATTR_USERNAME = "username";

    /**
     * 握手通过后写入会话属性的令牌 ID，用于广播前复查登出黑名单。
     */
    public static final String ATTR_TOKEN_ID = "tokenId";

    private final JwtTokenProvider jwtTokenProvider;

    private final TokenBlacklist tokenBlacklist;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String token = UriComponentsBuilder.fromUri(request.getURI())
                .build()
                .getQueryParams()
                .getFirst("token");
        if (token == null || token.isBlank()) {
            return reject(response, "缺少令牌");
        }
        try {
            Claims claims = jwtTokenProvider.parseToken(token);
            if (tokenBlacklist.isRevoked(claims.getId())) {
                return reject(response, "令牌已注销");
            }
            attributes.put(ATTR_USERNAME, claims.getSubject());
            attributes.put(ATTR_TOKEN_ID, claims.getId());
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return reject(response, "令牌无效或已过期");
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 无需后置处理
    }

    private boolean reject(ServerHttpResponse response, String reason) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        log.debug("实时通道握手被拒绝：{}", reason);
        return false;
    }
}
