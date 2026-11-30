package com.lvbosen.thermal.module.analysis.controller;

import com.alibaba.excel.EasyExcel;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyFilter;
import com.lvbosen.thermal.module.analysis.energy.excel.TimeSharingEnergyExcelRow;
import com.lvbosen.thermal.module.analysis.energy.service.TimeSharingEnergyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 数据分析导出接口。
 *
 * <p>设计文档 §6.2 以 POST /analysis/export 作为三个分析页的统一导出入口；
 * 本票先实现分时能耗导出，后续能耗数据、运行数据接入时再按类型扩展请求体。</p>
 */
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
@Validated
@Tag(name = "数据分析导出", description = "按当前筛选条件导出分析页 Excel")
public class AnalysisExportController {

    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final TimeSharingEnergyService timeSharingEnergyService;

    @PostMapping("/export")
    @PreAuthorize("hasAuthority('analysis:export')")
    @Operation(summary = "导出分时能耗 Excel", description = "列与页面一致，范围等于当前筛选条件，不受分页限制")
    public void exportTimeSharingEnergy(@Valid @RequestBody TimeSharingEnergyFilter filter,
                                        HttpServletResponse response) throws IOException {
        List<TimeSharingEnergyExcelRow> rows = timeSharingEnergyService.listForExport(filter).stream()
                .map(TimeSharingEnergyExcelRow::from)
                .toList();

        String fileName = "分时能耗_"
                + filter.getStartDate().format(FILE_DATE_FORMAT) + "_"
                + filter.getEndDate().format(FILE_DATE_FORMAT) + ".xlsx";
        String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encodedName);

        EasyExcel.write(response.getOutputStream(), TimeSharingEnergyExcelRow.class)
                .sheet("分时能耗")
                .doWrite(rows);
    }
}
