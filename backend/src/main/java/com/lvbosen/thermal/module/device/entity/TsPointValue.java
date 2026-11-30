package com.lvbosen.thermal.module.device.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 测点历史值（窄表）。
 * <p>电表类测点的 pointValue 表示采集周期内的区间电量（kWh），不是累计读数；
 * 分时聚合按时间桶直接求和。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ts_point_value")
public class TsPointValue extends BaseEntity {

    private Long pointId;

    private LocalDateTime ts;

    private BigDecimal pointValue;

    /**
     * 数据质量：1 正常，0 异常。
     */
    private Integer quality;
}
