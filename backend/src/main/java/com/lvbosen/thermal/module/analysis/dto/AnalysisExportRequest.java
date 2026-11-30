package com.lvbosen.thermal.module.analysis.dto;

import com.lvbosen.thermal.module.analysis.energy.dto.EnergyByDeviceFilter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据分析统一导出请求。
 *
 * <p>三个分析页共用 {@code POST /analysis/export}，用 {@code type} 区分导出内容；
 * 筛选字段直接复用能耗数据的查询条件，分时能耗按自身口径转换设备 ID 后使用。
 * 当前支持分时能耗与能耗数据，运行数据由后续票据接入。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "数据分析导出请求")
public class AnalysisExportRequest extends EnergyByDeviceFilter {

    @NotNull(message = "导出类型不能为空")
    @Schema(description = "导出类型：TIME_SHARING / ENERGY_BY_DEVICE", example = "ENERGY_BY_DEVICE")
    private AnalysisExportType type;
}
