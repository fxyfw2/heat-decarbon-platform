package com.lvbosen.thermal.module.dispatch.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.dispatch.service.DispatchService;
import com.lvbosen.thermal.module.dispatch.vo.DispatchIndicatorVO;
import com.lvbosen.thermal.module.dispatch.vo.LoadForecastVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 优化调度查询接口。
 */
@RestController
@RequestMapping("/api/v1/dispatch")
@RequiredArgsConstructor
@Tag(name = "优化调度", description = "四项指标与 24 小时负荷预测、实测对比及电价阶梯")
public class DispatchController {

    private final DispatchService dispatchService;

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
}
