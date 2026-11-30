package com.lvbosen.thermal.module.analysis.dto;

import com.lvbosen.thermal.module.analysis.TimeGranularity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 数据分析统一导出请求。
 *
 * <p>三个分析页共用 {@code POST /analysis/export}，用 {@code type} 区分导出内容；
 * 筛选字段按三个页面的并集定义，分时能耗按自身口径转换设备 ID，
 * 能耗数据使用设备筛选，运行数据忽略设备 ID。当前支持分时能耗、能耗数据与运行数据。</p>
 */
@Data
@Schema(description = "数据分析导出请求")
public class AnalysisExportRequest {

    @NotNull(message = "导出类型不能为空")
    @Schema(description = "导出类型：TIME_SHARING / ENERGY_BY_DEVICE / RUN_DATA", example = "ENERGY_BY_DEVICE")
    private AnalysisExportType type;

    @Schema(description = "设备 ID；仅分时能耗与能耗数据使用", example = "1")
    private Long deviceId;

    @Schema(description = "时间粒度：HOUR / DAY / MONTH", example = "DAY")
    private TimeGranularity granularity = TimeGranularity.DAY;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", description = "开始日期 yyyy-MM-dd", example = "2026-11-26")
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", description = "结束日期 yyyy-MM-dd", example = "2026-11-30")
    private LocalDate endDate;
}
