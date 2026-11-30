package com.lvbosen.thermal.module.settlement.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.settlement.service.SettlementService;
import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 账单结算接口。
 *
 * <p>本批只交付对账查询的试算与打印；正式单据生成、历史回查与邮件发送由对账结算票提供。</p>
 */
@RestController
@RequestMapping("/api/v1/settlement")
@RequiredArgsConstructor
@Validated
@Tag(name = "账单结算", description = "按任意日期区间试算结算单")
public class SettlementController {

    private final SettlementService settlementService;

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
}
