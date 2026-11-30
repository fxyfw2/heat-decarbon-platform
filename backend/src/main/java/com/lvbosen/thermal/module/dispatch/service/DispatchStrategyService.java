package com.lvbosen.thermal.module.dispatch.service;

import com.lvbosen.thermal.module.dispatch.dto.StrategyIssueRequest;
import com.lvbosen.thermal.module.dispatch.vo.DispatchStrategyListVO;
import com.lvbosen.thermal.module.dispatch.vo.StrategyIssueBatchVO;
import com.lvbosen.thermal.module.dispatch.vo.StrategyIssueResultVO;

import java.time.LocalDate;

/**
 * 调度策略服务：规则生成、单条下发与一键全部下发。
 */
public interface DispatchStrategyService {

    /**
     * 查询指定日期的策略卡片；当日无策略且存在预测时按规则补生成。
     *
     * @param date 策略日期，缺省取当天
     */
    DispatchStrategyListVO list(LocalDate date);

    /**
     * 生成指定日期的策略并落库；已有策略或缺少预测/电价时跳过，重复调用不产生重复行。
     */
    int generate(LocalDate date);

    /**
     * 单条下发：二次确认由前端完成；重复下发同一策略返回已有记录，不新增执行记录。
     */
    StrategyIssueResultVO issue(Long strategyId, StrategyIssueRequest request);

    /**
     * 一键全部下发指定日期（缺省当天）的待确认策略；已下发的策略跳过并计入 skippedCount。
     */
    StrategyIssueBatchVO issueAll(LocalDate date, StrategyIssueRequest request);
}
