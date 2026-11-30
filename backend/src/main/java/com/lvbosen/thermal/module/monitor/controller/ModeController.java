package com.lvbosen.thermal.module.monitor.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.monitor.dto.ModeSwitchRequest;
import com.lvbosen.thermal.module.monitor.service.ModeControlService;
import com.lvbosen.thermal.module.monitor.vo.ModeStateVO;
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

/**
 * 运行模式接口。
 * <p>查询用于页面首次加载兜底，切换成功后由实时通道推送最新状态。</p>
 */
@RestController
@RequestMapping("/api/v1/monitor/mode")
@RequiredArgsConstructor
@Tag(name = "运行总览", description = "运行模式查询与切换")
public class ModeController {

    private final ModeControlService modeControlService;

    @GetMapping
    @PreAuthorize("hasAuthority('monitor:view')")
    @Operation(summary = "查询运行模式", description = "返回当前运行模式与调节模式，实时通道未连接时的兜底取数")
    public Result<ModeStateVO> state() {
        return Result.ok(modeControlService.getState());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('monitor:mode')")
    @Operation(summary = "切换运行模式", description = "同时提交运行模式与调节模式，成功后写操作日志并立即广播")
    public Result<ModeStateVO> switchMode(@Valid @RequestBody ModeSwitchRequest request) {
        return Result.ok(modeControlService.switchMode(request));
    }
}
