package com.lvbosen.thermal.module.ops.alarm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报警记录页六项统计卡。
 */
@Data
@Schema(description = "告警统计")
public class AlarmStatsVO {

    @Schema(description = "今日已处理告警数", example = "0")
    private long todayHandled;

    @Schema(description = "今日产生的告警数", example = "0")
    private long todayTotal;

    @Schema(description = "今日确认并进入处理中的告警数", example = "0")
    private long todayProcessing;

    @Schema(description = "已处理告警总数", example = "8")
    private long handled;

    @Schema(description = "设备告警总数（含已抑制与已忽略）", example = "12")
    private long total;

    @Schema(description = "处理中告警数", example = "3")
    private long processing;
}
