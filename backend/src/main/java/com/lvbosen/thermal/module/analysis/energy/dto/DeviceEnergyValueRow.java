package com.lvbosen.thermal.module.analysis.energy.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备能耗宽表取值行：某设备在某时间桶的电量。
 */
@Data
public class DeviceEnergyValueRow {

    /**
     * 统计时点：时为整点，日为 00:00，月为当月 1 日 00:00。
     */
    private LocalDateTime statTime;

    private Long deviceId;

    private BigDecimal energy;
}
