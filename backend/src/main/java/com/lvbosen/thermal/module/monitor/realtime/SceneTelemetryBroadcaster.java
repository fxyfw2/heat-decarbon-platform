package com.lvbosen.thermal.module.monitor.realtime;

import com.lvbosen.thermal.common.realtime.RealtimeMessage;
import com.lvbosen.thermal.common.realtime.RealtimeSessionRegistry;
import com.lvbosen.thermal.module.monitor.scene.service.SceneService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 3D 组态遥测推送：按实时通道间隔向在线会话广播设备状态与测点最新值。
 *
 * <p>与模式状态推送分开调度，组态查询失败时不阻断模式心跳。无连接时不查库、
 * 不序列化；数据库短暂不可用时保持连接不中断，只记录一次 WARN，前端继续展示
 * 最后一次收到的标注，恢复后下一次推送自动补齐。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SceneTelemetryBroadcaster {

    private final RealtimeSessionRegistry sessionRegistry;

    private final SceneService sceneService;

    /**
     * 记录连续失败状态，避免数据库故障期间每 5 秒刷一条同样的告警。
     */
    private volatile boolean failureLogged;

    @Scheduled(fixedRateString = "${thermal.realtime.push-interval-ms:5000}")
    public void broadcastScene() {
        if (sessionRegistry.sessionCount() == 0) {
            return;
        }
        try {
            sessionRegistry.broadcast(
                    RealtimeMessage.of(RealtimeMessage.TYPE_DEVICE_TELEMETRY, sceneService.getScene()));
            failureLogged = false;
        } catch (RuntimeException ex) {
            if (!failureLogged) {
                log.warn("3D 组态遥测广播失败，沿用最近一次快照：{}", ex.getMessage());
                failureLogged = true;
            }
        }
    }
}
