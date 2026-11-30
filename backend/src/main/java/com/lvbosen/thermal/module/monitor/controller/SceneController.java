package com.lvbosen.thermal.module.monitor.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.monitor.scene.service.SceneService;
import com.lvbosen.thermal.module.monitor.scene.vo.SceneVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 3D 组态快照接口。
 */
@RestController
@RequestMapping("/api/v1/monitor")
@RequiredArgsConstructor
@Tag(name = "3D 组态", description = "设备运行状态与测点最新值")
public class SceneController {

    private final SceneService sceneService;

    @GetMapping("/scene")
    @PreAuthorize("hasAuthority('monitor:view')")
    @Operation(summary = "查询 3D 组态快照", description = "返回设备运行状态与测点最新值，作为实时通道未连接时的首屏数据")
    public Result<SceneVO> scene() {
        return Result.ok(sceneService.getScene());
    }
}
