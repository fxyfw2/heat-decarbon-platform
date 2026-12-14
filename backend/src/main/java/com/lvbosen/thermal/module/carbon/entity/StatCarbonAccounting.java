package com.lvbosen.thermal.module.carbon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 碳排放核算：按月记录基准排放、实际排放与减碳量。
 *
 * <p>基准排放 =（热泵基准燃气量 + 电锅炉基准燃气量 + 管网节约汽量折算燃气量）× 天然气排放因子；
 * 实际排放 =（热泵 + 循环泵 + 电锅炉）外购电量 × 电网排放因子；减碳量等于两者之差，
 * 两个因子与耗量一并落库，保证单据与页面可复算（ADR-0014）。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stat_carbon_accounting")
public class StatCarbonAccounting extends BaseEntity {

    /**
     * 统计月份 yyyy-MM。
     */
    private String statMonth;

    /**
     * 基准排放（tCO2）。
     */
    private BigDecimal baseEmission;

    /**
     * 实际排放（tCO2）。
     */
    private BigDecimal actualEmission;

    /**
     * 减碳量（tCO2），恒等于基准排放 − 实际排放。
     */
    private BigDecimal reduction;

    /**
     * 基准情景天然气消耗量（m3）。
     */
    private BigDecimal gasConsumption;

    /**
     * 实际情景外购电量（kWh），含热泵、循环泵与电锅炉。
     */
    private BigDecimal powerConsumption;

    /**
     * 天然气排放因子（kgCO2/m3）快照。
     */
    private BigDecimal gasFactor;

    /**
     * 电网排放因子（kgCO2/kWh）快照。
     */
    private BigDecimal gridFactor;

    private String remark;
}
