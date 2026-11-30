package com.lvbosen.thermal.module.ops.alarm.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 告警列表行。
 */
@Data
@Schema(description = "告警记录")
public class AlarmRecordVO {

    @Schema(description = "告警 ID")
    private Long id;

    @Schema(description = "告警编号", example = "ALM20260920001")
    private String alarmNo;

    @Schema(description = "设备 ID")
    private Long deviceId;

    @Schema(description = "设备名称", example = "蓄热水罐")
    private String deviceName;

    @Schema(description = "告警内容", example = "水箱高液位报警，请关闭热泵系统并启动排水")
    private String alarmContent;

    @Schema(description = "告警类型编码", example = "THRESHOLD")
    private String alarmType;

    @Schema(description = "告警类型名称", example = "阈值管理")
    private String alarmTypeLabel;

    @Schema(description = "告警级别编码", example = "CRITICAL")
    private String alarmLevel;

    @Schema(description = "告警级别名称", example = "严重")
    private String alarmLevelLabel;

    @Schema(description = "状态编码", example = "PROCESSING")
    private String status;

    @Schema(description = "状态名称", example = "处理中")
    private String statusLabel;

    @Schema(description = "触发值")
    private BigDecimal triggerValue;

    @Schema(description = "阈值")
    private BigDecimal thresholdValue;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "告警时间")
    private LocalDateTime alarmTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "处理说明")
    private String handleRemark;

    @Schema(description = "是否处于抑制状态", example = "false")
    private boolean suppressed;
}
