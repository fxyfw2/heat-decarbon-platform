package com.lvbosen.thermal.module.ops.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 健康评分规则：按设备类型配置四项特征权重、低分阈值与剩余寿命基准年限。
 *
 * <p>同一设备类型允许保留多条历史规则，评估与查询取 {@code enabled = 1} 中 ID 最大的一条；
 * 规则缺失时回退代码默认值，回退口径记录在 ADR-0013。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_health_rule")
public class OpsHealthRule extends BaseEntity {

    private Long deviceTypeId;

    private String ruleName;

    /**
     * 运行时长权重（%）。
     */
    private BigDecimal runtimeWeight;

    /**
     * 启停次数权重（%）。
     */
    private BigDecimal startstopWeight;

    /**
     * 效率劣化权重（%）。
     */
    private BigDecimal efficiencyWeight;

    /**
     * 振动电流权重（%）。
     */
    private BigDecimal vibrationWeight;

    /**
     * 低分阈值，低于该分数进入置顶预警。
     */
    private BigDecimal lowScoreThreshold;

    /**
     * 剩余寿命基准年限；设备台账未配置设计寿命时使用。
     */
    private BigDecimal remainingLifeBaseYears;

    /**
     * 是否启用：1 启用，0 停用。
     */
    private Integer enabled;

    private String remark;
}
