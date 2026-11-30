package com.lvbosen.thermal.module.dispatch.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 调度策略：某时段内热源投运组合与蓄放热计划的执行建议。
 *
 * <p>策略由规则引擎生成后落库，等待人工单条或一键下发；状态从 {@code PENDING} 流转到
 * {@code ISSUED}，不自动执行。唯一键 {@code (strategy_date, period_start, period_end, strategy_type)}
 * 防止同一天重复生成同一条策略。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_dispatch_strategy")
public class BizDispatchStrategy extends BaseEntity {

    private LocalDate strategyDate;

    /**
     * 执行开始时段（含）。
     */
    private LocalTime periodStart;

    /**
     * 执行结束时段（不含）；小于开始时段表示跨零点。
     */
    private LocalTime periodEnd;

    /**
     * 策略类型编码，见 {@link com.lvbosen.thermal.module.dispatch.enums.DispatchStrategyType}。
     */
    private String strategyType;

    private String strategyName;

    /**
     * 涉及设备名称，逗号分隔，仅用于卡片展示。
     */
    private String deviceTags;

    private BigDecimal expectedBenefit;

    /**
     * 状态编码，见 {@link com.lvbosen.thermal.module.dispatch.enums.DispatchStrategyStatus}。
     */
    private String status;

    private Integer sortNo;

    private String remark;
}
