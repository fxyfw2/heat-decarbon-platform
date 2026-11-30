package com.lvbosen.thermal.module.analysis.run.dto;

import com.lvbosen.thermal.module.analysis.TimeGranularity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 运行数据查询条件：页面筛选与 Excel 导出共用。
 *
 * <p>运行数据是系统级汇总口径，没有设备维度，因此不提供设备筛选。</p>
 */
@Data
@Schema(description = "运行数据查询条件")
public class RunDataFilter {

    @Schema(description = "时间粒度：HOUR / DAY / MONTH", example = "DAY")
    private TimeGranularity granularity = TimeGranularity.DAY;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", description = "开始日期 yyyy-MM-dd", example = "2026-11-26")
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", description = "结束日期 yyyy-MM-dd", example = "2026-11-30")
    private LocalDate endDate;
}
