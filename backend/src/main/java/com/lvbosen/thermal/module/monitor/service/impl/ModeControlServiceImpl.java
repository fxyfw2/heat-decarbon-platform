package com.lvbosen.thermal.module.monitor.service.impl;

import com.lvbosen.thermal.common.realtime.RealtimeMessage;
import com.lvbosen.thermal.common.realtime.RealtimeSessionRegistry;
import com.lvbosen.thermal.module.monitor.dto.ModeSwitchRequest;
import com.lvbosen.thermal.module.monitor.service.ModeControlService;
import com.lvbosen.thermal.module.monitor.state.RunModeState;
import com.lvbosen.thermal.module.monitor.vo.ModeStateVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 运行模式控制实现。
 *
 * <p>模式是实时控制权状态，单机部署下保存在进程内，不落业务表；每次成功切换写一条
 * 操作日志，并立即通过实时通道广播，使在线页面的模式徽标与按钮状态同步更新。
 * 物理侧控制服务不在本期范围，切换结果以本状态为准，后续接入控制服务时在此处追加下发。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModeControlServiceImpl implements ModeControlService {

    private static final String LOG_MODULE = "运行总览";

    private static final String ACTION_SWITCH = "模式切换";

    private final RunModeState runModeState;

    private final OperationLogService operationLogService;

    private final RealtimeSessionRegistry realtimeSessionRegistry;

    @Override
    public ModeStateVO getState() {
        return runModeState.snapshot();
    }

    /**
     * 切换方法加锁，使“读取旧值 → 比较 → 写入 → 记日志 → 广播”成为一个原子序列；
     * 否则两个并发请求可能都判定为有变化，写出重复日志并广播两份快照。
     */
    @Override
    public synchronized ModeStateVO switchMode(ModeSwitchRequest request) {
        ModeStateVO before = runModeState.snapshot();
        if (before.getRunMode().equals(request.getRunMode().name())
                && before.getAdjustMode().equals(request.getAdjustMode().name())) {
            return before;
        }

        ModeStateVO after = runModeState.switchMode(request.getRunMode(), request.getAdjustMode());
        String detail = describe(before, after);
        operationLogService.recordSuccess(LOG_MODULE, ACTION_SWITCH, detail);
        realtimeSessionRegistry.broadcast(RealtimeMessage.of(RealtimeMessage.TYPE_MODE_STATE, after));
        log.info("运行模式切换完成：{}", detail);
        return after;
    }

    /**
     * 只描述发生变化的字段，避免日志出现“自动模式 → 自动模式”的噪声。
     */
    private String describe(ModeStateVO before, ModeStateVO after) {
        StringBuilder detail = new StringBuilder();
        if (!before.getRunMode().equals(after.getRunMode())) {
            detail.append("运行模式：")
                    .append(before.getRunModeLabel())
                    .append(" → ")
                    .append(after.getRunModeLabel());
        }
        if (!before.getAdjustMode().equals(after.getAdjustMode())) {
            if (detail.length() > 0) {
                detail.append("；");
            }
            detail.append("调节模式：")
                    .append(before.getAdjustModeLabel())
                    .append(" → ")
                    .append(after.getAdjustModeLabel());
        }
        return detail.toString();
    }
}
