package com.lvbosen.thermal.module.config.boiler.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.config.boiler.dto.BoilerPeriodSaveRequest;
import com.lvbosen.thermal.module.config.boiler.service.BoilerPeriodService;
import com.lvbosen.thermal.module.config.boiler.vo.BoilerPeriodVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 电锅炉运行时段配置接口。
 */
@RestController
@RequestMapping("/api/v1/config/boiler-period")
@RequiredArgsConstructor
@Tag(name = "电锅炉运行配置", description = "电极蒸汽锅炉允许运行时段的查询与整份保存")
public class BoilerPeriodController {

    private final BoilerPeriodService boilerPeriodService;

    @GetMapping
    @PreAuthorize("hasAuthority('strategy:boiler')")
    @Operation(summary = "查询电锅炉运行时段", description = "按配置顺序返回当前生效的时段列表")
    public Result<List<BoilerPeriodVO>> list() {
        return Result.ok(boilerPeriodService.listEffective());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('strategy:boiler:edit')")
    @Operation(summary = "保存电锅炉运行时段", description = "整份替换保存；起止时间非法或时段重叠时拒绝并指出冲突行")
    public Result<List<BoilerPeriodVO>> save(@Valid @RequestBody BoilerPeriodSaveRequest request) {
        return Result.ok(boilerPeriodService.save(request.getPeriods()));
    }
}
