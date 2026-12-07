package com.lvbosen.thermal.module.ops.health.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.ops.health.dto.HealthQuery;
import com.lvbosen.thermal.module.ops.health.dto.HealthWorkOrderRequest;
import com.lvbosen.thermal.module.ops.health.service.DeviceHealthConvertService;
import com.lvbosen.thermal.module.ops.health.service.DeviceHealthQueryService;
import com.lvbosen.thermal.module.ops.health.vo.HealthDetailVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthDeviceVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthSummaryVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备健康接口：四项统计、健康列表、评分详情与低分设备转工单。
 *
 * <p>部署探活的 {@code GET /api/v1/health} 由系统模块提供，与本控制器同前缀但不冲突；
 * 本控制器的路径均带子路径且需要 {@code ops:health} 认证。</p>
 */
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Validated
@Tag(name = "设备健康", description = "健康评分、预警与转工单")
public class DeviceHealthController {

    private final DeviceHealthQueryService deviceHealthQueryService;

    private final DeviceHealthConvertService deviceHealthConvertService;

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('ops:health')")
    @Operation(summary = "健康统计", description = "平均健康分、低分设备数、待维护设备数与台账总数，随类型筛选收窄")
    public Result<HealthSummaryVO> summary(@Valid @ModelAttribute HealthQuery query) {
        return Result.ok(deviceHealthQueryService.summary(query));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('ops:health')")
    @Operation(summary = "设备健康列表", description = "每台设备最新一次评估，含健康分、效率、剩余寿命与建议")
    public Result<List<HealthDeviceVO>> list(@Valid @ModelAttribute HealthQuery query) {
        return Result.ok(deviceHealthQueryService.list(query));
    }

    @GetMapping("/{deviceId}/detail")
    @PreAuthorize("hasAuthority('ops:health')")
    @Operation(summary = "设备健康详情", description = "评分构成、生效规则与最近 12 次评估趋势")
    public Result<HealthDetailVO> detail(@PathVariable Long deviceId) {
        return Result.ok(deviceHealthQueryService.detail(deviceId));
    }

    @PostMapping("/{deviceId}/convert")
    @PreAuthorize("hasAuthority('ops:health:convert')")
    @Operation(summary = "低分设备转工单", description = "来源固定为健康预警，初始进入待接单；未低于阈值或已有未闭环健康工单时拒绝")
    public Result<WorkOrderVO> convert(@PathVariable Long deviceId,
                                       @Valid @RequestBody HealthWorkOrderRequest request) {
        return Result.ok(deviceHealthConvertService.convert(deviceId, request));
    }
}
