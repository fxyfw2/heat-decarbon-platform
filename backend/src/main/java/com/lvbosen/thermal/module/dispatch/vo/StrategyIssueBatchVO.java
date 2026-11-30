package com.lvbosen.thermal.module.dispatch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 一键全部下发结果：统计本次实际下发、跳过与总条数。
 */
@Data
@Schema(description = "一键全部下发结果")
public class StrategyIssueBatchVO {

    @Schema(description = "本次实际下发条数")
    private Integer issuedCount;

    @Schema(description = "跳过条数（已下发或状态不可下发）")
    private Integer skippedCount;

    @Schema(description = "当日策略总数")
    private Integer total;

    @Schema(description = "结果说明", example = "已下发 5 条策略，跳过 1 条")
    private String message;

    @Schema(description = "本次新增的下发记录")
    private List<StrategyIssueResultVO> records;
}
