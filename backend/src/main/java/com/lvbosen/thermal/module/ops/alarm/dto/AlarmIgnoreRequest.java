package com.lvbosen.thermal.module.ops.alarm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 忽略告警请求：忽略原因选填，写入告警的处理说明。
 */
@Data
@Schema(description = "忽略告警请求")
public class AlarmIgnoreRequest {

    @Size(max = 500, message = "忽略原因不能超过 500 个字符")
    @Schema(description = "忽略原因", example = "短时波动，已恢复")
    private String remark;
}
