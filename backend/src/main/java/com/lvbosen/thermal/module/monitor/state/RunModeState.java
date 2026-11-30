package com.lvbosen.thermal.module.monitor.state;

import com.lvbosen.thermal.module.monitor.enums.AdjustMode;
import com.lvbosen.thermal.module.monitor.enums.RunMode;
import com.lvbosen.thermal.module.monitor.vo.ModeStateVO;
import org.springframework.stereotype.Component;

/**
 * 运行模式内存态。
 * <p>控制权属于实时状态而非业务单据，单机部署下保存在进程内；模式切换接口在运行总览票实现，
 * 本票只提供推送所需的只读快照。</p>
 */
@Component
public class RunModeState {

    private volatile RunMode runMode = RunMode.AUTO;

    private volatile AdjustMode adjustMode = AdjustMode.ECONOMY;

    public ModeStateVO snapshot() {
        RunMode currentMode = runMode;
        AdjustMode currentAdjustMode = adjustMode;
        return ModeStateVO.builder()
                .runMode(currentMode.name())
                .runModeLabel(currentMode.getLabel())
                .adjustMode(currentAdjustMode.name())
                .adjustModeLabel(currentAdjustMode.getLabel())
                .build();
    }
}
