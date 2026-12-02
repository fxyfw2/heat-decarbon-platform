package com.lvbosen.thermal.module.ops.workorder.support;

import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderStatus;

import java.time.LocalDateTime;

/**
 * 超时口径：未闭环且已到达或超过要求完成时间。
 * <p>看板与统计按当前时刻实时判定，不依赖 {@code overdue_flag} 快照；
 * 流转时仍回写该字段，保持库内值与展示口径一致。</p>
 */
public final class WorkOrderOverdue {

    private WorkOrderOverdue() {
    }

    public static boolean isOverdue(String status, LocalDateTime deadline, LocalDateTime now) {
        return deadline != null
                && !WorkOrderStatus.CLOSED.name().equals(status)
                && !deadline.isAfter(now);
    }
}
