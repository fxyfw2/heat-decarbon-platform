package com.lvbosen.thermal.module.analysis.energy.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 能耗数据宽表行。
 *
 * <p>取值按 {@link EnergyByDeviceMatrixVO#getColumns()} 的顺序排列，末位为系统总表；
 * 缺失计量数据统一为 0，保证前端与 Excel 不出现 null。</p>
 */
@Data
@AllArgsConstructor
@Schema(description = "能耗数据宽表行")
public class EnergyByDeviceRowVO {

    @Schema(description = "时间点：小时为 yyyy-MM-dd HH:00，日为 yyyy-MM-dd，月为 yyyy-MM",
            example = "2026-11-30")
    private String time;

    @Schema(description = "各列能耗（kWh），顺序与 columns 一致")
    private List<BigDecimal> values;
}
