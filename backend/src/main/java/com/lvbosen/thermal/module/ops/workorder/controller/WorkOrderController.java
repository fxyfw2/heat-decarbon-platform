package com.lvbosen.thermal.module.ops.workorder.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderFlowRequest;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderQuery;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderAttachmentService;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderCommandService;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderQueryService;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderAttachmentFile;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderAttachmentVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderDetailVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderStatsVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 维保工单接口：四列看板、四项统计、设备下拉、手动建单、详情、流转与附件。
 */
@RestController
@RequestMapping("/api/v1/workorder")
@RequiredArgsConstructor
@Validated
@Tag(name = "维保工单", description = "看板、统计、建单、流转与附件")
public class WorkOrderController {

    private final WorkOrderQueryService workOrderQueryService;

    private final WorkOrderCommandService workOrderCommandService;

    private final WorkOrderAttachmentService workOrderAttachmentService;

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

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ops:workorder')")
    @Operation(summary = "工单详情", description = "含流转时间线与附件列表")
    public Result<WorkOrderDetailVO> detail(@PathVariable Long id) {
        return Result.ok(workOrderQueryService.getDetail(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "手动建单", description = "来源固定为手动，初始状态为待接单，编号按日流水生成")
    public Result<WorkOrderVO> create(@Valid @RequestBody WorkOrderCreateRequest request) {
        return Result.ok(workOrderCommandService.create(request));
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "接单", description = "待接单 → 处理中，记录接单时间与流转记录")
    public Result<WorkOrderDetailVO> accept(@PathVariable Long id,
                                            @Valid @RequestBody(required = false)
                                            WorkOrderFlowRequest request) {
        return Result.ok(workOrderCommandService.accept(id, remarkOf(request)));
    }

    @PostMapping("/{id}/process")
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "开始处理", description = "处理中状态记录实际开工时间与说明，不改变状态")
    public Result<WorkOrderDetailVO> process(@PathVariable Long id,
                                             @Valid @RequestBody(required = false)
                                             WorkOrderFlowRequest request) {
        return Result.ok(workOrderCommandService.process(id, remarkOf(request)));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "提交验收", description = "处理中 → 待验收，记录处理完成时间")
    public Result<WorkOrderDetailVO> submit(@PathVariable Long id,
                                            @Valid @RequestBody(required = false)
                                            WorkOrderFlowRequest request) {
        return Result.ok(workOrderCommandService.submit(id, remarkOf(request)));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "验收闭环", description = "待验收 → 已闭环，回填处理耗时")
    public Result<WorkOrderDetailVO> close(@PathVariable Long id,
                                           @Valid @RequestBody(required = false)
                                           WorkOrderFlowRequest request) {
        return Result.ok(workOrderCommandService.close(id, remarkOf(request)));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "验收退回", description = "待验收 → 处理中，退回原因必填")
    public Result<WorkOrderDetailVO> reject(@PathVariable Long id,
                                            @Valid @RequestBody(required = false)
                                            WorkOrderFlowRequest request) {
        return Result.ok(workOrderCommandService.reject(id, remarkOf(request)));
    }

    @PostMapping("/{id}/attachments")
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "上传附件", description = "仅支持图片与 PDF 白名单，单文件大小受配置限制")
    public Result<WorkOrderAttachmentVO> uploadAttachment(@PathVariable Long id,
                                                          @RequestParam("file") MultipartFile file) {
        return Result.ok(workOrderAttachmentService.upload(id, file));
    }

    @GetMapping("/{id}/attachments/{attachmentId}/preview")
    @PreAuthorize("hasAuthority('ops:workorder')")
    @Operation(summary = "预览附件", description = "以 inline 方式返回附件二进制，供图片或 PDF 在线查看")
    public ResponseEntity<Resource> previewAttachment(@PathVariable Long id,
                                                      @PathVariable Long attachmentId) {
        WorkOrderAttachmentFile file = workOrderAttachmentService.loadFile(id, attachmentId);
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(file.contentType());
        } catch (InvalidMediaTypeException ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        String disposition = ContentDisposition.inline()
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build()
                .toString();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(file.size())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .header("X-Content-Type-Options", "nosniff")
                .body(new FileSystemResource(file.path()));
    }

    @DeleteMapping("/{id}/attachments/{attachmentId}")
    @PreAuthorize("hasAuthority('ops:workorder:manage')")
    @Operation(summary = "删除附件", description = "逻辑删除附件元数据，并尽力删除物理文件")
    public Result<Void> deleteAttachment(@PathVariable Long id, @PathVariable Long attachmentId) {
        workOrderAttachmentService.delete(id, attachmentId);
        return Result.ok();
    }

    private static String remarkOf(WorkOrderFlowRequest request) {
        return request == null ? null : request.getRemark();
    }
}
