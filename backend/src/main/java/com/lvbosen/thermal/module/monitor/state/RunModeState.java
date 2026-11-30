package com.lvbosen.thermal.module.monitor.state;

import com.lvbosen.thermal.module.monitor.enums.AdjustMode;
import com.lvbosen.thermal.module.monitor.enums.RunMode;
import com.lvbosen.thermal.module.monitor.vo.ModeStateVO;
import org.springframework.stereotype.Component;

/**
 * 运行模式内存态。
 * <p>控制权属于实时状态而非业务单据，单机部署下保存在进程内。模式切换由
 * {@code ModeControlService} 串行化调用，切换成功后立即通过实时通道广播，
 * 不等待下一次定时推送。</p>
 */
@Component
public class RunModeState {

    private volatile RunMode runMode = RunMode.AUTO;

    private volatile AdjustMode adjustMode = AdjustMode.ECONOMY;

    /**
     * 同时更新运行模式与调节模式，返回切换后的快照。
     * <p>两个字段一次写入，读取方只会看到切换前或切换后的完整组合。</p>
     */
    public synchronized ModeStateVO switchMode(RunMode targetRunMode, AdjustMode targetAdjustMode) {
        this.runMode = targetRunMode;
        this.adjustMode = targetAdjustMode;
        return snapshot();
    }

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
