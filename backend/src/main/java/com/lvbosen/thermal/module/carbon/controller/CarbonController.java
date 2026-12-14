package com.lvbosen.thermal.module.carbon.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.carbon.dto.CarbonExportRequest;
import com.lvbosen.thermal.module.carbon.service.CarbonQueryService;
import com.lvbosen.thermal.module.carbon.support.CarbonReportAssembler;
import com.lvbosen.thermal.module.carbon.vo.CarbonBenchmarkVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonTrendVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonYearlyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 能效碳排接口：年度指标、月度趋势、能效对标与年度减碳报告导出。
 *
 * <p>路径与设计文档 §6.2 的四个端点一致；查询需 {@code carbon:view}，导出需
 * {@code carbon:export}，访客角色可查不可导出。{@code year} 缺省取最新有聚合数据的年份。</p>
 */
@RestController
@RequestMapping("/api/v1/carbon")
@RequiredArgsConstructor
@Tag(name = "能效碳排", description = "年度指标、能效对标与减碳报告")
public class CarbonController {

    private final CarbonQueryService carbonQueryService;

    @GetMapping("/yearly")
    @PreAuthorize("hasAuthority('carbon:view')")
    @Operation(summary = "年度指标", description = "年度供热量、减碳量、系统能效与余热回收贡献，等于各月聚合之和")
    public Result<CarbonYearlyVO> yearly(@RequestParam(required = false) Integer year) {
        return Result.ok(carbonQueryService.yearly(year));
    }

    @GetMapping("/trend")
    @PreAuthorize("hasAuthority('carbon:view')")
    @Operation(summary = "月度趋势", description = "1 至 12 月的供热量、减碳量与基准/实际排放，无数据月份标记 hasData=false")
    public Result<CarbonTrendVO> trend(@RequestParam(required = false) Integer year) {
        return Result.ok(carbonQueryService.trend(year));
    }

    @GetMapping("/benchmark")
    @PreAuthorize("hasAuthority('carbon:view')")
    @Operation(summary = "能效对标", description = "12 个月实际能效与行业均值/先进值，以及当月四维雷达")
    public Result<CarbonBenchmarkVO> benchmark(@RequestParam(required = false) Integer year) {
        return Result.ok(carbonQueryService.benchmark(year));
    }

    @PostMapping("/report/export")
    @PreAuthorize("hasAuthority('carbon:export')")
    @Operation(summary = "导出年度减碳报告", description = "Excel 含年度指标、月度趋势与能效雷达，文件名含年份")
    public void exportReport(@RequestBody(required = false) CarbonExportRequest request,
                             HttpServletResponse response) throws IOException {
        Integer year = request == null ? null : request.getYear();
        CarbonYearlyVO yearly = carbonQueryService.yearly(year);
        CarbonTrendVO trend = carbonQueryService.trend(yearly.getYear());
        CarbonBenchmarkVO benchmark = carbonQueryService.benchmark(yearly.getYear());

        prepareResponse(response, CarbonReportAssembler.fileName(yearly.getYear()));
        try (ExcelWriter writer = EasyExcel.write(response.getOutputStream())
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .build()) {
            WriteSheet yearlySheet = EasyExcel.writerSheet(0, "年度指标")
                    .head(CarbonReportAssembler.yearlyHead())
                    .build();
            writer.write(CarbonReportAssembler.yearlyRows(yearly), yearlySheet);

            WriteSheet trendSheet = EasyExcel.writerSheet(1, "月度趋势")
                    .head(CarbonReportAssembler.trendHead())
                    .build();
            writer.write(CarbonReportAssembler.trendRows(trend), trendSheet);

            WriteSheet radarSheet = EasyExcel.writerSheet(2, "能效雷达")
                    .head(CarbonReportAssembler.radarHead())
                    .build();
            writer.write(CarbonReportAssembler.radarRows(benchmark.getRadar()), radarSheet);
        }
    }

    private void prepareResponse(HttpServletResponse response, String fileName) {
        String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encodedName);
    }
}
