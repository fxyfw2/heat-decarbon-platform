package com.lvbosen.thermal.module.analysis.energy.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 分时能耗分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "分时能耗分页查询条件")
public class TimeSharingEnergyQuery extends TimeSharingEnergyFilter {

    @Min(value = 1, message = "页码不能小于 1")
    @Schema(description = "页码", example = "1")
    private long pageNum = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    @Schema(description = "每页条数", example = "10")
    private long pageSize = 10;
}
