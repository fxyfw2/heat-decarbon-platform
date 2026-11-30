package com.lvbosen.thermal.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登出令牌黑名单，按 jti 记录至令牌自然过期为止。
 * <p>单机部署下使用进程内存储；重启后黑名单清空，已在令牌有效期内的旧令牌会重新可用，
 * 这是无状态 JWT 的单机简化取舍，已在 README 的实现说明中标注。</p>
 */
@Slf4j
@Component
public class TokenBlacklist {

    private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revoke(String tokenId, Instant expireAt) {
        if (tokenId == null || tokenId.isBlank()) {
            return;
        }
        revokedTokens.put(tokenId, expireAt);
    }

    public boolean isRevoked(String tokenId) {
        if (tokenId == null || tokenId.isBlank()) {
            return false;
        }
        Instant expireAt = revokedTokens.get(tokenId);
        if (expireAt == null) {
            return false;
        }
        if (expireAt.isBefore(Instant.now())) {
            revokedTokens.remove(tokenId);
            return false;
        }
        return true;
    }
}
