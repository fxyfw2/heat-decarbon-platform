package com.lvbosen.thermal.module.settlement.controller;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.settlement.dto.SettlementMonthQuery;
import com.lvbosen.thermal.module.settlement.service.SettlementDocumentService;
import com.lvbosen.thermal.module.settlement.service.SettlementMailService;
import com.lvbosen.thermal.module.settlement.service.SettlementService;
import com.lvbosen.thermal.module.settlement.vo.SettlementDocumentVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementListItemVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementSendResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 账单结算接口。
 *
 * <p>对账查询按任意区间试算并直接打印；对账结算按月生成正式单据、固化快照、按月回查并
 * 推送邮件。试算不落库，正式单据生成后金额与明细不再更新。</p>
 */
@RestController
@RequestMapping("/api/v1/settlement")
@RequiredArgsConstructor
@Validated
@Tag(name = "账单结算", description = "对账试算、正式结算单生成与历史回查、邮件推送")
public class SettlementController {

    private final SettlementService settlementService;

    private final SettlementDocumentService settlementDocumentService;

    private final SettlementMailService settlementMailService;

    @GetMapping("/preview")
    @PreAuthorize("hasAuthority('settlement:query')")
    @Operation(summary = "对账试算",
            description = "按日期区间生成结算单预览；起止日期缺省取最新聚合日期往前 5 天，缺电价或计量数据时拒绝")
    public Result<SettlementPreviewVO> preview(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "开始日期 yyyy-MM-dd", example = "2026-08-01")
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "结束日期 yyyy-MM-dd", example = "2026-08-05")
            LocalDate endDate) {
        return Result.ok(settlementService.preview(startDate, endDate));
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAuthority('settlement:settle')")
    @Operation(summary = "按月生成正式结算单",
            description = "按自然月生成并固化快照；同月重复提交返回已有单据，未来月份、缺数据或缺电价时拒绝")
    public Result<SettlementDocumentVO> generate(
            @RequestParam
            @Parameter(description = "结算月份 yyyy-MM", example = "2026-11")
            String month) {
        return Result.ok(settlementDocumentService.generate(month));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('settlement:settle')")
    @Operation(summary = "分页查询历史结算单", description = "按月过滤，按月份倒序返回主表摘要")
    public Result<PageResult<SettlementListItemVO>> list(@Valid @ModelAttribute SettlementMonthQuery query) {
        return Result.ok(settlementDocumentService.list(query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('settlement:settle')")
    @Operation(summary = "查询结算单详情", description = "读取生成时固化的快照，不重新计算，供页面查看与再次打印")
    public Result<SettlementDocumentVO> detail(@PathVariable Long id) {
        return Result.ok(settlementDocumentService.detail(id));
    }

    @PostMapping("/{id}/send-email")
    @PreAuthorize("hasAuthority('settlement:send')")
    @Operation(summary = "发送结算单邮件",
            description = "按参数表配置的收件人推送快照正文；成功置为已发送，失败记录原因并保留已生成状态")
    public Result<SettlementSendResultVO> sendEmail(@PathVariable Long id) {
        return Result.ok(settlementMailService.sendEmail(id));
    }
}
