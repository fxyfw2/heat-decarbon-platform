package com.lvbosen.thermal.module.ops.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 告警分页查询条件，实时告警与历史列表共用。
 */
@Data
@Schema(description = "告警分页查询条件")
public class AlarmQuery {

    @Min(value = 1, message = "页码不能小于 1")
    @Schema(description = "页码", example = "1")
    private long pageNum = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    @Schema(description = "每页条数", example = "10")
    private long pageSize = 10;

    @Schema(description = "设备名称，模糊匹配")
    private String deviceName;

    @Schema(description = "告警类型：THRESHOLD / STATE / COMMUNICATION / SYSTEM")
    private String alarmType;

    @Schema(description = "告警级别：CRITICAL / MAJOR / MINOR / INFO")
    private String alarmLevel;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "告警日期下界（含）", example = "2026-11-01")
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "告警日期上界（含）", example = "2026-11-30")
    private LocalDate endDate;
}
