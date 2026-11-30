package com.lvbosen.thermal.module.ops.alarm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 告警抑制：在生效期内屏蔽匹配告警的实时提醒，但不删除告警记录。
 *
 * <p>{@code alarmId} 非空表示只抑制单条告警；为空且 {@code deviceId} 非空表示抑制该设备的全部活跃告警。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_alarm_suppress")
public class OpsAlarmSuppress extends BaseEntity {

    private Long ruleId;

    private Long deviceId;

    private Long alarmId;

    private String suppressReason;

    private LocalDateTime effectiveStart;

    private LocalDateTime effectiveEnd;

    /**
     * 状态：ACTIVE / EXPIRED / CANCELLED；是否生效仍以生效期为准。
     */
    private String status;

    private Long operatorId;

    private String remark;
}
