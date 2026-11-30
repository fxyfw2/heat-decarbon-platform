package com.lvbosen.thermal.module.dispatch.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 策略下发记录：一次下发动作对应一条记录，含下发人、时间与执行结果。
 *
 * <p>单条下发与一键下发都写入本表；重复下发同一策略不会新增记录，由策略状态
 * {@code PENDING → ISSUED} 的条件更新保证。{@code requestId} 全局唯一，用于前端重试时追踪。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_strategy_issue")
public class BizStrategyIssue extends BaseEntity {

    private Long strategyId;

    /**
     * 下发方式，见 {@link com.lvbosen.thermal.module.dispatch.enums.StrategyIssueType}。
     */
    private String issueType;

    private Long issueBy;

    private LocalDateTime issueTime;

    /**
     * 执行结果，见 {@link com.lvbosen.thermal.module.dispatch.enums.StrategyIssueResult}。
     */
    private String result;

    private String message;

    /**
     * 幂等请求号：前端每次确认下发生成一个，写入唯一索引。
     */
    private String requestId;
}
