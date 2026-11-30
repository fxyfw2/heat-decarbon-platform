package com.lvbosen.thermal.module.analysis.energy.dto;

import com.lvbosen.thermal.module.analysis.energy.EnergyGranularity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 分时能耗查询条件：页面筛选与 Excel 导出共用。
 */
@Data
@Schema(description = "分时能耗查询条件")
public class TimeSharingEnergyFilter {

    @Schema(description = "设备 ID；0 或空表示系统总表", example = "0")
    private Long deviceId = 0L;

    @Schema(description = "时间粒度：HOUR / DAY / MONTH", example = "DAY")
    private EnergyGranularity granularity = EnergyGranularity.DAY;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", description = "开始日期 yyyy-MM-dd", example = "2026-11-26")
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", description = "结束日期 yyyy-MM-dd", example = "2026-11-30")
    private LocalDate endDate;
}
