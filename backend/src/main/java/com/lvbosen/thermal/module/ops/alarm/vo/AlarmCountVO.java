package com.lvbosen.thermal.module.ops.alarm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 未处理告警计数，供顶部告警铃铛展示。
 */
@Data
@AllArgsConstructor
@Schema(description = "未处理告警计数")
public class AlarmCountVO {

    @Schema(description = "未处理且未被抑制的告警数", example = "0")
    private long count;
}
