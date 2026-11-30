package com.lvbosen.thermal.module.settlement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 历史结算单分页查询条件。
 */
@Data
@Schema(description = "历史结算单分页查询条件")
public class SettlementMonthQuery {

    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "月份格式应为 yyyy-MM")
    @Schema(description = "结算月份 yyyy-MM，缺省查全部月份", example = "2026-11")
    private String month;

    @Min(value = 1, message = "页码不能小于 1")
    @Schema(description = "页码", example = "1")
    private long pageNum = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    @Schema(description = "每页条数", example = "10")
    private long pageSize = 10;
}
