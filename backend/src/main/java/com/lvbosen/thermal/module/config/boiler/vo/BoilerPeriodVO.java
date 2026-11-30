package com.lvbosen.thermal.module.config.boiler.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalTime;

/**
 * 电锅炉运行时段展示项。
 */
@Data
@Schema(description = "电锅炉运行时段")
public class BoilerPeriodVO {

    @Schema(description = "主键")
    private Long id;

    @JsonFormat(pattern = "HH:mm")
    @Schema(type = "string", description = "开始时段（含）", example = "13:50")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm")
    @Schema(type = "string", description = "结束时段（不含）；小于开始时段表示跨零点", example = "22:00")
    private LocalTime endTime;

    @Schema(description = "是否运行：true 运行，false 停运")
    private Boolean running;

    @Schema(description = "展示顺序，从 1 开始")
    private Integer sortNo;
}
