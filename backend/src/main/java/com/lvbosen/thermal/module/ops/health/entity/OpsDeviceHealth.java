package com.lvbosen.thermal.module.ops.health.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备健康评估结果：某台设备某一天的健康分、特征快照、剩余寿命与运维建议。
 *
 * <p>每日评估任务按 {@code (device_id, assess_date)} 幂等写入；查询取每台设备的最新评估日期。
 * {@code currentValue} 按额定电流百分比记录，便于不同功率设备共用一套劣化判定。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_device_health")
public class OpsDeviceHealth extends BaseEntity {

    private Long deviceId;

    private LocalDate assessDate;

    /**
     * 健康分（百分制），由评分规则加权运行时长、启停次数、效率劣化与振动电流得出。
     */
    private BigDecimal healthScore;

    /**
     * 当前效率：热泵为 COP，锅炉、循环泵与余热回收为 0-1 的比值。
     */
    private BigDecimal efficiencyCurrent;

    /**
     * 额定效率，口径与 {@code efficiencyCurrent} 一致。
     */
    private BigDecimal efficiencyRated;

    /**
     * 累计运行时长（小时）。
     */
    private BigDecimal runningHours;

    /**
     * 累计启停次数。
     */
    private Integer startStopCount;

    /**
     * 振动值（mm/s）。
     */
    private BigDecimal vibration;

    /**
     * 电流负载，按额定电流百分比记录。
     */
    private BigDecimal currentValue;

    /**
     * 剩余寿命（年）。
     */
    private BigDecimal remainingLifeYears;

    /**
     * 运维建议。
     */
    private String suggestion;

    /**
     * 是否低分预警：1 是，0 否；该字段是评估时点快照，展示时按当前阈值重新判定。
     */
    private Integer lowScoreWarning;

    /**
     * 评分构成明细（JSON）：各分项得分、权重与劣化描述。
     */
    private String assessDetail;
}
