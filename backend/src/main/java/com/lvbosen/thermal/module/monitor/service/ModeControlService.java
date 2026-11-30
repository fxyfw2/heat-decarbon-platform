package com.lvbosen.thermal.module.monitor.service;

import com.lvbosen.thermal.module.monitor.dto.ModeSwitchRequest;
import com.lvbosen.thermal.module.monitor.vo.ModeStateVO;

/**
 * 运行模式控制服务：读取当前状态、切换模式并留痕。
 */
public interface ModeControlService {

    /**
     * 读取当前运行模式与调节模式。
     */
    ModeStateVO getState();

    /**
     * 切换运行模式与调节模式；成功后写入操作日志并立即广播。
     */
    ModeStateVO switchMode(ModeSwitchRequest request);
}
