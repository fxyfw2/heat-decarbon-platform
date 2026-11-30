package com.lvbosen.thermal.module.analysis.run.controller;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataQuery;
import com.lvbosen.thermal.module.analysis.run.service.RunDataService;
import com.lvbosen.thermal.module.analysis.run.vo.RunDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运行数据查询接口；导出统一走 /api/v1/analysis/export。
 */
@RestController
@RequestMapping("/api/v1/analysis/run-data")
@RequiredArgsConstructor
@Validated
@Tag(name = "运行数据", description = "按时间粒度查询热泵供热量与分区蒸汽流量")
public class RunDataController {

    private final RunDataService runDataService;

    @GetMapping
    @PreAuthorize("hasAuthority('analysis:run')")
    @Operation(summary = "分页查询运行数据",
            description = "粒度支持 HOUR / DAY / MONTH，日期区间按粒度限长；无设备维度")
    public Result<PageResult<RunDataVO>> page(@Valid @ModelAttribute RunDataQuery query) {
        return Result.ok(runDataService.page(query));
    }
}
