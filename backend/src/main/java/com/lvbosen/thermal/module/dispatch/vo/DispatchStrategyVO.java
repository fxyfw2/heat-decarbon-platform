package com.lvbosen.thermal.module.dispatch.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 调度策略卡片：时段、类型、涉及设备、预计收益与下发状态。
 */
@Data
@Schema(description = "调度策略卡片")
public class DispatchStrategyVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "策略日期", example = "2026-11-30")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate strategyDate;

    @Schema(type = "string", description = "执行开始时段（含）", example = "23:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime periodStart;

    @Schema(type = "string", description = "执行结束时段（不含）；小于开始时段表示跨零点", example = "08:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime periodEnd;

    @Schema(description = "时段展示文案", example = "23:00 - 08:00")
    private String periodLabel;

    @Schema(description = "策略类型编码", example = "VALLEY_STORAGE")
    private String strategyType;

    @Schema(description = "策略名称", example = "谷段蓄热")
    private String strategyName;

    @Schema(description = "涉及设备名称")
    private List<String> deviceTags;

    @Schema(description = "预计收益（元）", example = "2080.00")
    private BigDecimal expectedBenefit;

    @Schema(description = "状态编码：PENDING / ISSUED / EXECUTED / CANCELLED", example = "PENDING")
    private String status;

    @Schema(description = "状态名称", example = "待确认")
    private String statusLabel;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "生成说明")
    private String remark;

    @Schema(description = "最近一次下发记录；未下发时为 null")
    private StrategyIssueVO latestIssue;
}
