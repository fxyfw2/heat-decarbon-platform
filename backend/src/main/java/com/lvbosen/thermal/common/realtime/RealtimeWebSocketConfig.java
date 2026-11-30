package com.lvbosen.thermal.common.realtime;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * 实时通道注册：路径固定为 {@code /ws/realtime}，与设计文档 §6 一致。
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class RealtimeWebSocketConfig implements WebSocketConfigurer {

    public static final String ENDPOINT = "/ws/realtime";

    private final RealtimeWebSocketHandler realtimeWebSocketHandler;

    private final RealtimeHandshakeInterceptor realtimeHandshakeInterceptor;

    private final RealtimeProperties realtimeProperties;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(realtimeWebSocketHandler, ENDPOINT)
                .addInterceptors(realtimeHandshakeInterceptor)
                .setAllowedOriginPatterns(realtimeProperties.getAllowedOriginPatterns().toArray(String[]::new));
    }
}
