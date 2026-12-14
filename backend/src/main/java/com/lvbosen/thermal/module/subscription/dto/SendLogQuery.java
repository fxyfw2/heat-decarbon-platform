package com.lvbosen.thermal.module.subscription.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 发送日志分页查询条件。
 */
@Data
@Schema(description = "发送日志查询条件")
public class SendLogQuery {

    @Schema(description = "状态筛选：SUCCESS / FAIL；空表示全部", example = "FAIL")
    private String status;

    @Min(value = 1, message = "页码不能小于 1")
    @Schema(description = "页码", example = "1")
    private long pageNum = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    @Schema(description = "每页条数", example = "10")
    private long pageSize = 10;
}
