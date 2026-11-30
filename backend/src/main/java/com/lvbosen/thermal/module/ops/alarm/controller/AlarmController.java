package com.lvbosen.thermal.module.ops.alarm.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.ops.alarm.service.AlarmQueryService;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmCountVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警管理接口。当前只暴露顶部铃铛所需的未处理计数。
 */
@RestController
@RequestMapping("/api/v1/alarm")
@RequiredArgsConstructor
@Tag(name = "告警管理", description = "告警计数与告警处置")
public class AlarmController {

    private final AlarmQueryService alarmQueryService;

    @GetMapping("/unprocessed-count")
    @PreAuthorize("hasAuthority('ops:alarm')")
    @Operation(summary = "未处理告警数", description = "顶部告警铃铛使用；无告警时返回 0")
    public Result<AlarmCountVO> unprocessedCount() {
        return Result.ok(alarmQueryService.countUnprocessed());
    }
}
