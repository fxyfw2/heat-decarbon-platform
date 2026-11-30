package com.lvbosen.thermal.module.analysis.energy.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备能耗宽表时间桶：去重后的时/日/月时点。
 */
@Data
public class DeviceEnergyPeriodRow {

    /**
     * 统计时点：时为整点，日为 00:00，月为当月 1 日 00:00。
     */
    private LocalDateTime period;
}
