package com.lvbosen.thermal.module.ops.health.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备健康四项统计卡。
 *
 * <p>统计与列表共用同一批“每台设备最新一次评估”的行，按类型筛选后同时收窄，
 * 因此卡片数值与列表行数始终一致。</p>
 */
@Data
@Schema(description = "设备健康统计")
public class HealthSummaryVO {

    @Schema(description = "统计基准日，取最新一次评估日期", example = "2026-11-30")
    private LocalDate statDate;

    @Schema(description = "平均健康分，保留 1 位小数；无评估时为空", example = "79.9")
    private BigDecimal averageScore;

    @Schema(description = "低分设备数（低于阈值）", example = "2")
    private int lowScoreCount;

    @Schema(description = "低分阈值", example = "70.00")
    private BigDecimal lowScoreThreshold;

    @Schema(description = "待维护设备数（健康分低于 85）", example = "6")
    private int maintenanceCount;

    @Schema(description = "评估设备数，等于当前筛选下列表行数", example = "11")
    private int deviceTotal;

    @Schema(description = "绿色设备数", example = "5")
    private int greenCount;

    @Schema(description = "黄色设备数", example = "4")
    private int yellowCount;

    @Schema(description = "红色设备数", example = "2")
    private int redCount;
}
