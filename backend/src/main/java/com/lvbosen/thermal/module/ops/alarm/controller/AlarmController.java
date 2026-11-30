package com.lvbosen.thermal.module.ops.alarm.controller;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmIgnoreRequest;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmQuery;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmSuppressQuery;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmSuppressRequest;
import com.lvbosen.thermal.module.ops.alarm.service.AlarmCommandService;
import com.lvbosen.thermal.module.ops.alarm.service.AlarmQueryService;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmCountVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmRecordVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmStatsVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmSuppressVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警管理接口：铃铛计数、六项统计、实时/历史列表、处置与抑制。
 */
@RestController
@RequestMapping("/api/v1/alarm")
@RequiredArgsConstructor
@Tag(name = "告警管理", description = "告警计数、列表、处置与抑制")
public class AlarmController {

    private final AlarmQueryService alarmQueryService;

    private final AlarmCommandService alarmCommandService;

    @GetMapping("/unprocessed-count")
    @PreAuthorize("hasAuthority('ops:alarm')")
    @Operation(summary = "未处理告警数", description = "顶部告警铃铛使用；未被有效抑制的未处理告警才计数")
    public Result<AlarmCountVO> unprocessedCount() {
        return Result.ok(alarmQueryService.countUnprocessed());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('ops:alarm')")
    @Operation(summary = "告警统计", description = "今日已处理、今日告警、今日处理中、已处理、设备告警与处理中六项")
    public Result<AlarmStatsVO> stats() {
        return Result.ok(alarmQueryService.stats());
    }

    @GetMapping("/realtime")
    @PreAuthorize("hasAuthority('ops:alarm')")
    @Operation(summary = "实时告警", description = "未处理或处理中，且未被生效期内的抑制规则覆盖")
    public Result<PageResult<AlarmRecordVO>> realtime(@Valid @ModelAttribute AlarmQuery query) {
        return Result.ok(alarmQueryService.pageRealtime(query));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAuthority('ops:alarm')")
    @Operation(summary = "历史告警", description = "全部告警，含已处理、已忽略与已抑制记录")
    public Result<PageResult<AlarmRecordVO>> history(@Valid @ModelAttribute AlarmQuery query) {
        return Result.ok(alarmQueryService.pageHistory(query));
    }

    @GetMapping("/suppress")
    @PreAuthorize("hasAuthority('ops:alarm')")
    @Operation(summary = "抑制列表", description = "按设备名称分页查询抑制记录，状态按生效期实时推导")
    public Result<PageResult<AlarmSuppressVO>> suppressions(
            @Valid @ModelAttribute AlarmSuppressQuery query) {
        return Result.ok(alarmQueryService.pageSuppressions(query));
    }

    @PostMapping("/suppress")
    @PreAuthorize("hasAuthority('ops:alarm:handle')")
    @Operation(summary = "新增抑制", description = "抑制单条告警或整台设备的全部活跃告警")
    public Result<AlarmSuppressVO> createSuppression(@Valid @RequestBody AlarmSuppressRequest request) {
        return Result.ok(alarmCommandService.createSuppression(request));
    }

    @PostMapping("/suppress/{id}/cancel")
    @PreAuthorize("hasAuthority('ops:alarm:handle')")
    @Operation(summary = "取消抑制", description = "取消后仍活跃的告警恢复实时提醒")
    public Result<Void> cancelSuppression(@PathVariable Long id) {
        alarmCommandService.cancelSuppression(id);
        return Result.ok();
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('ops:alarm:handle')")
    @Operation(summary = "确认告警", description = "未处理 → 处理中，记录确认人与确认时间")
    public Result<AlarmRecordVO> confirm(@PathVariable Long id) {
        return Result.ok(alarmCommandService.confirm(id));
    }

    @PostMapping("/{id}/ignore")
    @PreAuthorize("hasAuthority('ops:alarm:handle')")
    @Operation(summary = "忽略告警", description = "未处理或处理中 → 已忽略，写入处理说明")
    public Result<AlarmRecordVO> ignore(@PathVariable Long id,
                                        @Valid @RequestBody(required = false) AlarmIgnoreRequest request) {
        String remark = request == null ? null : request.getRemark();
        return Result.ok(alarmCommandService.ignore(id, remark));
    }
}
