package com.lvbosen.thermal.module.ops.workorder.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 维保工单：来源、状态、负责人、时限与处理耗时。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_work_order")
public class OpsWorkOrder extends BaseEntity {

    /**
     * 工单编号，格式 GD-yyyyMMdd-XXX。
     */
    private String orderNo;

    private Long deviceId;

    /**
     * 设备名称快照，避免设备改名后历史工单失真。
     */
    private String deviceName;

    /**
     * 来源：MANUAL / HEALTH_WARNING / ALARM_CONVERT。
     */
    private String orderSource;

    private String title;

    private String description;

    /**
     * 状态：PENDING / PROCESSING / PENDING_ACCEPTANCE / CLOSED。
     */
    private String status;

    /**
     * 优先级：HIGH / NORMAL / LOW。
     */
    private String priority;

    private String assignee;

    private Long creatorId;

    private String creatorName;

    private LocalDateTime deadline;

    private LocalDateTime acceptTime;

    private LocalDateTime finishTime;

    private LocalDateTime closeTime;

    /**
     * 处理耗时（小时），闭环时回填。
     */
    private BigDecimal costHours;

    /**
     * 是否超时：1 是，0 否。
     */
    private Integer overdueFlag;

    private String remark;
}
