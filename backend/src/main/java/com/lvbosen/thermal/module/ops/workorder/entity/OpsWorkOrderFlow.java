package com.lvbosen.thermal.module.ops.workorder.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 工单流转记录：动作、前后状态、操作人、时间与备注。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_work_order_flow")
public class OpsWorkOrderFlow extends BaseEntity {

    private Long orderId;

    /**
     * 动作：CREATE / ACCEPT / PROCESS / SUBMIT / CLOSE / REJECT。
     */
    private String action;

    private String fromStatus;

    private String toStatus;

    private Long operatorId;

    private String operatorName;

    private LocalDateTime operateTime;

    private String remark;
}
