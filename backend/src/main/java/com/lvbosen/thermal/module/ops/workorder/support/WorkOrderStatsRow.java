package com.lvbosen.thermal.module.ops.workorder.support;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 统计月工单计数行，供 Mapper 聚合查询使用。
 */
@Data
public class WorkOrderStatsRow {

    private long monthTotal;

    private long closedCount;

    private BigDecimal avgCostHours;

    private long overdueCount;
}
