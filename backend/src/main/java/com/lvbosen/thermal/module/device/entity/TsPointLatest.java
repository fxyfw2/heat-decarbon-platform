package com.lvbosen.thermal.module.device.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 测点最新值：每个测点保留一行，供实时组态与看板读取。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ts_point_latest")
public class TsPointLatest extends BaseEntity {

    private Long pointId;

    private BigDecimal pointValue;

    private LocalDateTime ts;

    /**
     * 数据质量：1 正常，0 异常。
     */
    private Integer quality;
}
