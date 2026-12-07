package com.lvbosen.thermal.module.ops.health.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 设备健康列表与统计的筛选条件。
 */
@Data
@Schema(description = "设备健康查询条件")
public class HealthQuery {

    @Schema(description = "设备类型：HEAT_PUMP / BOILER / CIRCULATOR / WASTE_HEAT；空表示全部",
            example = "HEAT_PUMP")
    private String type;
}
