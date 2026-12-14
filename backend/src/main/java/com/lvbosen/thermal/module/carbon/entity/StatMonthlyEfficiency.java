package com.lvbosen.thermal.module.carbon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 月度能效统计：按月聚合供热量、系统电量与综合能效，并保存对标快照。
 *
 * <p>由碳排聚合任务按自然月写入，{@code stat_month} 唯一；月度供热量取
 * {@code stat_run_data} 小时行中热泵供应热量之和，系统电量只计热泵机组与循环泵
 * （系统边界与 ADR-0005 的 SCOP 口径一致），因此
 * {@code system_cop = heat_supply_gj ÷ (total_power_kwh × 0.0036)} 可直接复算。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stat_monthly_efficiency")
public class StatMonthlyEfficiency extends BaseEntity {

    /**
     * 统计月份 yyyy-MM。
     */
    private String statMonth;

    /**
     * 月度供热量（GJ）。
     */
    private BigDecimal heatSupplyGj;

    /**
     * 月度系统耗电量（kWh）：热泵机组 + 循环泵，不含电锅炉。
     */
    private BigDecimal totalPowerKwh;

    /**
     * 系统综合能效（COP）。
     */
    private BigDecimal systemCop;

    /**
     * 余热回收贡献（GJ），按月度供热量 × 余热回收占比估算。
     */
    private BigDecimal wasteHeatGj;

    /**
     * 行业均值能效快照，取写入时 {@code cfg_industry_benchmark} 的当年配置。
     */
    private BigDecimal industryAvgCop;

    /**
     * 行业先进能效快照，口径同上。
     */
    private BigDecimal industryAdvancedCop;
}
