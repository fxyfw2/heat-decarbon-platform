package com.lvbosen.thermal.module.dispatch.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 24 小时负荷预测与电价曲线：预测、实测与电价三组 96 点数据。
 *
 * <p>无预测或实测数据时对应数组为空；电价曲线在当月没有生效版本时为空。</p>
 */
@Data
@Schema(description = "24 小时负荷预测与电价")
public class LoadForecastVO {

    @Schema(description = "查询日期", example = "2026-11-30")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "是否存在模型预测数据")
    private Boolean hasForecast;

    @Schema(description = "是否存在实测运行数据")
    private Boolean hasActual;

    @Schema(description = "预测模型版本", example = "RULE-28D-V1")
    private String modelVersion;

    @Schema(description = "预测生成时间", example = "2026-11-30 06:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;

    @Schema(description = "热负荷预测 96 点，缺失时点为 null")
    private List<LoadPointVO> forecast;

    @Schema(description = "实测热负荷 96 点，缺失时点为 null")
    private List<LoadPointVO> actual;

    @Schema(description = "电价阶梯 96 点，无生效电价版本时为空")
    private List<PricePointVO> prices;

    /**
     * 单个时点的热负荷。
     */
    @Data
    @Schema(description = "热负荷时点")
    public static class LoadPointVO {

        @Schema(description = "时点 HH:mm", example = "08:15")
        private String time;

        @Schema(description = "热负荷（MW）", example = "5.236")
        private BigDecimal loadMw;
    }

    /**
     * 单个时点的电价与档位。
     */
    @Data
    @Schema(description = "电价时点")
    public static class PricePointVO {

        @Schema(description = "时点 HH:mm", example = "08:15")
        private String time;

        @Schema(description = "档位编码", example = "FLAT")
        private String priceTier;

        @Schema(description = "档位名称", example = "平段")
        private String priceTierLabel;

        @Schema(description = "电价（元/kWh）", example = "0.5800")
        private BigDecimal price;
    }
}
