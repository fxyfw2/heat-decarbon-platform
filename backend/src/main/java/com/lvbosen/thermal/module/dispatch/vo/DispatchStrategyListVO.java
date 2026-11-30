package com.lvbosen.thermal.module.dispatch.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 调度策略列表：按策略日期返回卡片与待确认数量。
 */
@Data
@Schema(description = "调度策略列表")
public class DispatchStrategyListVO {

    @Schema(description = "策略日期", example = "2026-11-30")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "当日是否存在模型预测数据")
    private Boolean hasForecast;

    @Schema(description = "策略总数")
    private Integer total;

    @Schema(description = "待确认数量")
    private Integer pendingCount;

    @Schema(description = "已下发数量（含已执行）")
    private Integer issuedCount;

    @Schema(description = "策略卡片")
    private List<DispatchStrategyVO> strategies;
}
