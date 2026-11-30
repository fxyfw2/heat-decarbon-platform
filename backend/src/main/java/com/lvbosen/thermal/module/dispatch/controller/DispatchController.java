package com.lvbosen.thermal.module.dispatch.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.dispatch.dto.StrategyIssueRequest;
import com.lvbosen.thermal.module.dispatch.service.DispatchService;
import com.lvbosen.thermal.module.dispatch.service.DispatchStrategyService;
import com.lvbosen.thermal.module.dispatch.service.ForecastReviewService;
import com.lvbosen.thermal.module.dispatch.vo.DispatchIndicatorVO;
import com.lvbosen.thermal.module.dispatch.vo.DispatchStrategyListVO;
import com.lvbosen.thermal.module.dispatch.vo.ForecastReviewVO;
import com.lvbosen.thermal.module.dispatch.vo.LoadForecastVO;
import com.lvbosen.thermal.module.dispatch.vo.StrategyIssueBatchVO;
import com.lvbosen.thermal.module.dispatch.vo.StrategyIssueResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 优化调度接口：指标、负荷曲线、策略卡片、下发与 T+1 回看。
 */
@RestController
@RequestMapping("/api/v1/dispatch")
@RequiredArgsConstructor
@Tag(name = "优化调度", description = "四项指标、24 小时负荷预测、调度策略下发与 T+1 回看")
public class DispatchController {

    private final DispatchService dispatchService;

    private final DispatchStrategyService dispatchStrategyService;

    private final ForecastReviewService forecastReviewService;

    @GetMapping("/indicators")
    @PreAuthorize("hasAuthority('strategy:dispatch')")
    @Operation(summary = "查询优化调度指标", description = "返回今日预测热负荷、预计节省电费、当前电价档位与蓄热水箱充热量")
    public Result<DispatchIndicatorVO> indicators() {
        return Result.ok(dispatchService.getIndicators());
    }

    @GetMapping("/load-forecast")
    @PreAuthorize("hasAuthority('strategy:dispatch')")
    @Operation(summary = "查询 24 小时负荷与电价曲线", description = "返回 96 点预测、实测热负荷与电价阶梯；无数据时对应数组为空")
    public Result<LoadForecastVO> loadForecast(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(dispatchService.getLoadForecast(date));
    }

    @GetMapping("/strategies")
    @PreAuthorize("hasAuthority('strategy:dispatch')")
    @Operation(summary = "查询调度策略卡片", description = "按日期返回策略卡片；当日无策略且存在预测时按规则补生成")
    public Result<DispatchStrategyListVO> strategies(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(dispatchStrategyService.list(date));
    }

    @PostMapping("/strategies/{id}/issue")
    @PreAuthorize("hasAuthority('strategy:issue')")
    @Operation(summary = "单条下发策略", description = "重复下发同一策略返回已有执行记录，不新增记录")
    public Result<StrategyIssueResultVO> issue(@PathVariable Long id,
                                               @Valid @RequestBody(required = false) StrategyIssueRequest request) {
        return Result.ok(dispatchStrategyService.issue(id, request == null ? new StrategyIssueRequest() : request));
    }

    @PostMapping("/issue-all")
    @PreAuthorize("hasAuthority('strategy:issue')")
    @Operation(summary = "一键全部下发", description = "下发指定日期（缺省当天）全部待确认策略；已下发的策略跳过并计入跳过数")
    public Result<StrategyIssueBatchVO> issueAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody(required = false) StrategyIssueRequest request) {
        return Result.ok(dispatchStrategyService.issueAll(date,
                request == null ? new StrategyIssueRequest() : request));
    }

    @GetMapping("/review")
    @PreAuthorize("hasAuthority('strategy:dispatch')")
    @Operation(summary = "查询 T+1 回看", description = "返回预测热量、实际热量、偏差率与模型可信结论；缺省回看昨天")
    public Result<ForecastReviewVO> review(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.ok(forecastReviewService.get(date));
    }
}
