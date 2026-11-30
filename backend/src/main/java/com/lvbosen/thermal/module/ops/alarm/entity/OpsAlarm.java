package com.lvbosen.thermal.module.ops.alarm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 告警记录：设备异常或测点越限产生的一条通知，状态在确认、忽略后流转。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_alarm")
public class OpsAlarm extends BaseEntity {

    private String alarmNo;

    private Long deviceId;

    /**
     * 设备名称快照，避免设备改名后历史告警展示漂移。
     */
    private String deviceName;

    private Long pointId;

    private String alarmContent;

    /**
     * 告警类型：THRESHOLD / STATE / COMMUNICATION / SYSTEM。
     */
    private String alarmType;

    /**
     * 告警级别：CRITICAL / MAJOR / MINOR / INFO。
     */
    private String alarmLevel;

    /**
     * 状态：UNHANDLED / PROCESSING / HANDLED / IGNORED。
     */
    private String status;

    private BigDecimal triggerValue;

    private BigDecimal thresholdValue;

    private LocalDateTime alarmTime;

    private Long confirmBy;

    private LocalDateTime confirmTime;

    private Long handleBy;

    private LocalDateTime handleTime;

    private String handleRemark;

    /**
     * 是否被抑制的快照标记；实时可见性以 {@code ops_alarm_suppress} 的有效期为准。
     */
    private Integer suppressed;
}
