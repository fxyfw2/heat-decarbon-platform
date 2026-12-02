package com.lvbosen.thermal.module.ops.workorder.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderQuery;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderCommandService;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderQueryService;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderStatsVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 维保工单接口：四列看板、四项统计、设备下拉与手动建单。
 */
@RestController
@RequestMapping("/api/v1/workorder")
@RequiredArgsConstructor
@Validated
@Tag(name = "维保工单", description = "看板、统计与手动建单")
public class WorkOrderController {

    private final WorkOrderQueryService workOrderQueryService;

    private final WorkOrderCommandService workOrderCommandService;

    @GetMapping("/kanban")
    @PreAuthorize("hasAuthority('ops:workorder')")
    @Operation(summary = "看板工单", description = "按来源筛选返回全部工单，前端按状态分列")
    public Result<List<WorkOrderVO>> kanban(@Valid @ModelAttribute WorkOrderQuery query) {
        return Result.ok(workOrderQueryService.listBoard(query));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('ops:workorder')")
    @Operation(summary = "工单统计", description = "本月工单数、闭环率、平均处理时长与未闭环超时数")
    public Result<WorkOrderStatsVO> stats() {
        return Result.ok(workOrderQueryService.stats());
    }

    @GetMapping("/devices")
    @PreAuthorize("hasAuthority('ops:workorder')")
    @Operation(summary = "设备下拉", description = "手动建单可选的设备台账")
    public Result<List<DeviceOptionVO>> devices() {
        return Result.ok(workOrderQueryService.listDevices());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "手动建单", description = "来源固定为手动，初始状态为待接单，编号按日流水生成")
    public Result<WorkOrderVO> create(@Valid @RequestBody WorkOrderCreateRequest request) {
        return Result.ok(workOrderCommandService.create(request));
    }
}
