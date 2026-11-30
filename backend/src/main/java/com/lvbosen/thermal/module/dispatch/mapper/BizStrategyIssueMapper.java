package com.lvbosen.thermal.module.dispatch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.dispatch.dto.StrategyIssueRow;
import com.lvbosen.thermal.module.dispatch.entity.BizStrategyIssue;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 策略下发记录数据访问。
 *
 * <p>列表与单条下发结果都需要展示操作人姓名，因此查询时联查 {@code sys_user}；
 * 用户被逻辑删除时仍保留历史记录，姓名取不到则回退“系统”。</p>
 */
@Mapper
public interface BizStrategyIssueMapper extends BaseMapper<BizStrategyIssue> {

    /**
     * 查询某策略日期的全部下发记录，按下发记录倒序，供服务层取每条策略的最近一次。
     */
    @Select("""
            SELECT i.id,
                   i.strategy_id,
                   s.strategy_name,
                   i.issue_type,
                   i.issue_by,
                   COALESCE(u.real_name, u.username, '系统') AS issue_by_name,
                   i.issue_time,
                   i.result,
                   i.message
            FROM biz_strategy_issue i
            INNER JOIN biz_dispatch_strategy s ON s.id = i.strategy_id AND s.deleted = 0
            LEFT JOIN sys_user u ON u.id = i.issue_by AND u.deleted = 0
            WHERE i.deleted = 0
              AND s.strategy_date = #{strategyDate}
            ORDER BY i.id DESC
            """)
    List<StrategyIssueRow> selectRowsByStrategyDate(@Param("strategyDate") LocalDate strategyDate);

    /**
     * 查询单条策略最近一次下发记录。
     */
    @Select("""
            SELECT i.id,
                   i.strategy_id,
                   s.strategy_name,
                   i.issue_type,
                   i.issue_by,
                   COALESCE(u.real_name, u.username, '系统') AS issue_by_name,
                   i.issue_time,
                   i.result,
                   i.message
            FROM biz_strategy_issue i
            INNER JOIN biz_dispatch_strategy s ON s.id = i.strategy_id AND s.deleted = 0
            LEFT JOIN sys_user u ON u.id = i.issue_by AND u.deleted = 0
            WHERE i.deleted = 0
              AND i.strategy_id = #{strategyId}
            ORDER BY i.id DESC
            LIMIT 1
            """)
    StrategyIssueRow selectLatestRowByStrategyId(@Param("strategyId") Long strategyId);
}
