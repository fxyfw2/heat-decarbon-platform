package com.lvbosen.thermal.module.ops.workorder.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrder;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderStatsRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 维保工单数据访问。
 */
@Mapper
public interface OpsWorkOrderMapper extends BaseMapper<OpsWorkOrder> {

    /**
     * 最新一条未删除工单的创建时间，用于统计月回退。
     */
    @Select("""
            SELECT MAX(create_time)
            FROM ops_work_order
            WHERE deleted = 0
            """)
    LocalDateTime selectLatestCreateTime();

    /**
     * 统计月工单数、闭环数与闭环平均耗时；超时数统计全部未闭环且已到时限的工单，
     * 不按月份截断，也不依赖 overdue_flag 快照。空表时计数为 0、平均值为 null。
     */
    @Select("""
            SELECT COUNT(*) AS monthTotal,
                   COALESCE(SUM(CASE WHEN status = 'CLOSED' THEN 1 ELSE 0 END), 0) AS closedCount,
                   AVG(CASE WHEN status = 'CLOSED' AND cost_hours IS NOT NULL
                            THEN cost_hours END) AS avgCostHours,
                   (SELECT COUNT(*)
                    FROM ops_work_order overdue
                    WHERE overdue.deleted = 0
                      AND overdue.status <> 'CLOSED'
                      AND overdue.deadline IS NOT NULL
                      AND overdue.deadline <= #{now}) AS overdueCount
            FROM ops_work_order
            WHERE deleted = 0
              AND create_time >= #{monthStart}
              AND create_time < #{monthEnd}
            """)
    WorkOrderStatsRow selectStats(@Param("monthStart") LocalDateTime monthStart,
                                  @Param("monthEnd") LocalDateTime monthEnd,
                                  @Param("now") LocalDateTime now);

    /**
     * 当日前缀下的最大流水号；按数字后缀取最大值，避免超过 999 后字符串比较失真。
     * 含逻辑删除行，避免与唯一键冲突。
     */
    @Select("""
            SELECT MAX(CAST(SUBSTRING(order_no, CHAR_LENGTH(#{prefix}) + 1) AS UNSIGNED))
            FROM ops_work_order
            WHERE order_no LIKE CONCAT(#{prefix}, '%')
            """)
    Integer selectMaxOrderSeq(@Param("prefix") String prefix);
}
