package com.lvbosen.thermal.module.carbon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 行业能效基准：按年份与指标编码配置行业均值、行业先进值与目标值。
 *
 * <p>能效碳排页读取当年配置绘制对标线与雷达目标；目标值修改后下一次查询即生效，
 * 无需重跑聚合。运行总览与碳排页共用同一份基准表（ADR-0005、ADR-0014）。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cfg_industry_benchmark")
public class CfgIndustryBenchmark extends BaseEntity {

    private Integer benchmarkYear;

    /**
     * 指标编码：SYSTEM_COP / HEAT_PUMP_COP / BOILER_EFFICIENCY / REDUCTION。
     */
    private String metricCode;

    private String metricName;

    private String unit;

    private BigDecimal industryAvg;

    private BigDecimal industryAdvanced;

    /**
     * 目标值：雷达图目标系列与减碳完成率的对照值。
     */
    private BigDecimal targetValue;

    private String remark;
}
