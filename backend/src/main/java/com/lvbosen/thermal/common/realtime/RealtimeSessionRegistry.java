package com.lvbosen.thermal.common.realtime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lvbosen.thermal.common.security.TokenBlacklist;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 实时通道会话注册表：登记连接、移除断线会话、序列化并广播消息。
 * <p>所有会话用 {@link ConcurrentWebSocketSessionDecorator} 包装，避免多个推送任务并发写同一连接。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RealtimeSessionRegistry {

    private static final int SEND_TIME_LIMIT_MS = 5_000;

    private static final int BUFFER_SIZE_BYTES = 512 * 1024;

    private final ObjectMapper objectMapper;

    private final TokenBlacklist tokenBlacklist;

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public void register(WebSocketSession session) {
        sessions.put(session.getId(),
                new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_BYTES));
        log.debug("实时通道连接建立：sessionId={}, 在线={}", session.getId(), sessions.size());
    }

    public void unregister(WebSocketSession session) {
        sessions.remove(session.getId());
        log.debug("实时通道连接关闭：sessionId={}, 在线={}", session.getId(), sessions.size());
    }

    public int sessionCount() {
        return sessions.size();
    }

    public void broadcast(RealtimeMessage<?> message) {
        if (sessions.isEmpty()) {
            return;
        }
        String payload;
        try {
            payload = objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException ex) {
            log.error("实时消息序列化失败：type={}", message.getType(), ex);
            return;
        }
        sessions.values().forEach(session -> {
            if (isTokenRevoked(session)) {
                closeRevokedSession(session);
                return;
            }
            sendPayload(session, payload);
        });
    }

    /**
     * 登出只把 jti 写入黑名单，已建立的连接需要在下次广播时被识别并断开。
     */
    private boolean isTokenRevoked(WebSocketSession session) {
        Object tokenId = session.getAttributes().get(RealtimeHandshakeInterceptor.ATTR_TOKEN_ID);
        return tokenId instanceof String id && tokenBlacklist.isRevoked(id);
    }

    private void closeRevokedSession(WebSocketSession session) {
        sessions.remove(session.getId());
        try {
            session.close(CloseStatus.POLICY_VIOLATION);
        } catch (IOException ex) {
            log.debug("关闭已注销令牌的实时连接失败：sessionId={}, reason={}", session.getId(), ex.getMessage());
        }
    }

    private void sendPayload(WebSocketSession session, String payload) {
        if (!session.isOpen()) {
            sessions.remove(session.getId());
            return;
        }
        try {
            session.sendMessage(new TextMessage(payload));
        } catch (IOException | RuntimeException ex) {
            // 发送超时或缓冲区超限以运行时异常抛出，单个会话失败不能中断整轮广播。
            log.warn("实时消息发送失败，移除会话：sessionId={}, reason={}", session.getId(), ex.getMessage());
            sessions.remove(session.getId());
        }
    }
}
