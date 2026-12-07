package com.lvbosen.thermal.module.ops.health.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 设备健康详情：列表字段 + 评分构成、规则、振动电流与历史趋势。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "设备健康详情")
public class HealthDetailVO extends HealthDeviceVO {

    @Schema(description = "振动值（mm/s）", example = "1.80")
    private BigDecimal vibration;

    @Schema(description = "电流负载（额定电流百分比）", example = "82.50")
    private BigDecimal currentValue;

    @Schema(description = "评分构成")
    private HealthBreakdownVO breakdown;

    @Schema(description = "当前生效规则")
    private HealthRuleVO rule;

    @Schema(description = "最近 12 次评估，按日期升序")
    private List<HealthTrendVO> history;
}
