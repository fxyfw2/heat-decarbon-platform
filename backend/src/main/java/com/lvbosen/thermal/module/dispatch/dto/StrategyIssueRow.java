package com.lvbosen.thermal.module.dispatch.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 下发记录查询行：下发记录与策略、操作人姓名联查，供页面展示操作人与执行结果。
 */
@Data
public class StrategyIssueRow {

    private Long id;

    private Long strategyId;

    private String strategyName;

    private String issueType;

    private Long issueBy;

    private String issueByName;

    private LocalDateTime issueTime;

    private String result;

    private String message;
}
