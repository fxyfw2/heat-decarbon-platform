package com.lvbosen.thermal.module.analysis.energy.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 能耗数据宽表响应：列定义、分页信息与当前页数据。
 *
 * <p>宽表行列结构随设备配置变化，故在标准分页体之外增加列信息，
 * 不复用固定字段的 {@code PageResult}；导出时 pageNum = 1、pageSize = 行数。</p>
 */
@Data
@AllArgsConstructor
@Schema(description = "能耗数据宽表响应")
public class EnergyByDeviceMatrixVO {

    @Schema(description = "列定义；末列为系统总表")
    private List<EnergyDeviceColumnVO> columns;

    @Schema(description = "当前页码", example = "1")
    private long pageNum;

    @Schema(description = "每页条数", example = "10")
    private long pageSize;

    @Schema(description = "行总数（去重后的时间点数量）")
    private long total;

    @Schema(description = "当前页数据行")
    private List<EnergyByDeviceRowVO> records;
}
