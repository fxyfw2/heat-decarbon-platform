package com.lvbosen.thermal.module.config.boiler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

/**
 * 单条电锅炉运行时段入参。
 */
@Data
@Schema(description = "单条电锅炉运行时段")
public class BoilerPeriodItem {

    @NotNull(message = "开始时段不能为空")
    @JsonFormat(pattern = "HH:mm")
    @Schema(type = "string", description = "开始时段（含），格式 HH:mm", example = "13:50")
    private LocalTime startTime;

    @NotNull(message = "结束时段不能为空")
    @JsonFormat(pattern = "HH:mm")
    @Schema(type = "string", description = "结束时段（不含），格式 HH:mm；小于开始时段表示跨零点", example = "22:00")
    private LocalTime endTime;

    @NotNull(message = "是否运行不能为空")
    @Schema(description = "是否运行：true 运行，false 停运")
    private Boolean running;
}
