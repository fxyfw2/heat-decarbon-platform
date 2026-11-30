package com.lvbosen.thermal.module.ops.alarm.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 新增告警抑制请求。
 *
 * <p>{@code alarmId} 与 {@code deviceId} 至少填写一个：填 {@code alarmId} 时只抑制该条告警，
 * 否则抑制该设备下全部未处理与处理中告警。</p>
 */
@Data
@Schema(description = "新增告警抑制请求")
public class AlarmSuppressRequest {

    @Schema(description = "被抑制的告警 ID；填写后优先于 deviceId", example = "12")
    private Long alarmId;

    @Schema(description = "设备 ID，填写后抑制该设备全部活跃告警", example = "8")
    private Long deviceId;

    @NotBlank(message = "请填写抑制原因")
    @Size(max = 255, message = "抑制原因不能超过 255 个字符")
    @Schema(description = "抑制原因", example = "排温传感器偶发跳变，待备件更换")
    private String suppressReason;

    @NotNull(message = "请选择生效开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "生效开始时间", example = "2026-11-30 08:00:00")
    private LocalDateTime effectiveStart;

    @NotNull(message = "请选择生效结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "生效结束时间", example = "2026-12-07 08:00:00")
    private LocalDateTime effectiveEnd;
}
