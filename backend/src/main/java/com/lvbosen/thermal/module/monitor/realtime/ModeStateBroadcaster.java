package com.lvbosen.thermal.module.monitor.realtime;

import com.lvbosen.thermal.common.realtime.RealtimeMessage;
import com.lvbosen.thermal.common.realtime.RealtimeSessionRegistry;
import com.lvbosen.thermal.module.monitor.state.RunModeState;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 运行模式状态推送：按配置间隔向全部在线会话广播。
 * <p>无连接时直接返回，避免空转序列化与日志噪声。</p>
 */
@Component
@RequiredArgsConstructor
public class ModeStateBroadcaster {

    private final RealtimeSessionRegistry sessionRegistry;

    private final RunModeState runModeState;

    @Scheduled(fixedRateString = "${thermal.realtime.push-interval-ms:5000}")
    public void broadcastModeState() {
        if (sessionRegistry.sessionCount() == 0) {
            return;
        }
        sessionRegistry.broadcast(RealtimeMessage.of(RealtimeMessage.TYPE_MODE_STATE, runModeState.snapshot()));
    }
}
