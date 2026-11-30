package com.lvbosen.thermal.module.monitor.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.monitor.overview.OverviewPeriod;
import com.lvbosen.thermal.module.monitor.overview.service.OverviewService;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运行总览指标接口。
 */
@RestController
@RequestMapping("/api/v1/monitor")
@RequiredArgsConstructor
@Tag(name = "运行总览", description = "节能、减碳、收益与能效指标")
public class OverviewController {

    private final OverviewService overviewService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('monitor:view')")
    @Operation(summary = "查询总览指标", description = "按日/月/年返回三组指标与能效监测，周期以统计锚点日为截止日")
    public Result<OverviewVO> overview(
            @RequestParam(defaultValue = "DAY")
            @Parameter(description = "统计周期：DAY / MONTH / YEAR", example = "DAY") String period) {
        return Result.ok(overviewService.getOverview(OverviewPeriod.parse(period)));
    }
}
