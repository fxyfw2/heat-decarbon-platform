package com.lvbosen.thermal.module.ops.alarm.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 抑制列表行：既可能是单条告警抑制，也可能是设备级抑制。
 */
@Data
@Schema(description = "告警抑制记录")
public class AlarmSuppressVO {

    @Schema(description = "抑制记录 ID")
    private Long id;

    @Schema(description = "设备 ID")
    private Long deviceId;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "被抑制的告警 ID；设备级抑制为空")
    private Long alarmId;

    @Schema(description = "被抑制的告警编号")
    private String alarmNo;

    @Schema(description = "被抑制的告警内容")
    private String alarmContent;

    @Schema(description = "抑制范围编码：ALARM 单条 / DEVICE 设备级", example = "ALARM")
    private String scope;

    @Schema(description = "抑制范围名称", example = "本条告警")
    private String scopeLabel;

    @Schema(description = "抑制原因")
    private String suppressReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "生效开始时间")
    private LocalDateTime effectiveStart;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "生效结束时间")
    private LocalDateTime effectiveEnd;

    @Schema(description = "库内状态编码", example = "ACTIVE")
    private String status;

    @Schema(description = "展示状态：生效中 / 待生效 / 已过期 / 已取消", example = "生效中")
    private String statusLabel;

    @Schema(description = "操作人姓名")
    private String operatorName;

    @Schema(description = "是否可取消：库内生效中且尚未过期", example = "true")
    private boolean cancellable;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
