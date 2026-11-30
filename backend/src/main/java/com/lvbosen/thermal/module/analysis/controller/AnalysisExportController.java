package com.lvbosen.thermal.module.analysis.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.lvbosen.thermal.module.analysis.dto.AnalysisExportRequest;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyByDeviceFilter;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyFilter;
import com.lvbosen.thermal.module.analysis.energy.excel.TimeSharingEnergyExcelRow;
import com.lvbosen.thermal.module.analysis.energy.service.EnergyByDeviceService;
import com.lvbosen.thermal.module.analysis.energy.service.TimeSharingEnergyService;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyConstants;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyByDeviceMatrixVO;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyByDeviceRowVO;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyDeviceColumnVO;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataFilter;
import com.lvbosen.thermal.module.analysis.run.excel.RunDataExcelRow;
import com.lvbosen.thermal.module.analysis.run.service.RunDataService;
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
import java.util.ArrayList;
import java.util.List;

/**
 * 数据分析导出接口。
 *
 * <p>设计文档 §6.2 以 POST /analysis/export 作为三个分析页的统一导出入口；
 * 请求体的 {@code type} 决定导出内容，支持分时能耗、能耗数据与运行数据。</p>
 */
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
@Validated
@Tag(name = "数据分析导出", description = "按当前筛选条件导出分析页 Excel")
public class AnalysisExportController {

    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    private final TimeSharingEnergyService timeSharingEnergyService;
    private final EnergyByDeviceService energyByDeviceService;
    private final RunDataService runDataService;

    @PostMapping("/export")
    @PreAuthorize("hasAuthority('analysis:export')")
    @Operation(summary = "导出分析页 Excel",
            description = "按 type 分派；列与页面一致，范围等于当前筛选条件，不受分页限制")
    public void export(@Valid @RequestBody AnalysisExportRequest request,
                       HttpServletResponse response) throws IOException {
        switch (request.getType()) {
            case TIME_SHARING -> exportTimeSharingEnergy(request, response);
            case ENERGY_BY_DEVICE -> exportEnergyByDevice(request, response);
            case RUN_DATA -> exportRunData(request, response);
        }
    }

    /**
     * 分时能耗导出：时间 + 总能耗 + 五个档位，固定表头。
     */
    private void exportTimeSharingEnergy(AnalysisExportRequest request,
                                         HttpServletResponse response) throws IOException {
        TimeSharingEnergyFilter filter = new TimeSharingEnergyFilter();
        filter.setDeviceId(request.getDeviceId() == null
                ? EnergyConstants.SYSTEM_TOTAL_DEVICE_ID : request.getDeviceId());
        filter.setGranularity(request.getGranularity());
        filter.setStartDate(request.getStartDate());
        filter.setEndDate(request.getEndDate());

        List<TimeSharingEnergyExcelRow> rows = timeSharingEnergyService.listForExport(filter).stream()
                .map(TimeSharingEnergyExcelRow::from)
                .toList();

        prepareResponse(response, "分时能耗_"
                + filter.getStartDate().format(FILE_DATE_FORMAT) + "_"
                + filter.getEndDate().format(FILE_DATE_FORMAT) + ".xlsx");
        EasyExcel.write(response.getOutputStream(), TimeSharingEnergyExcelRow.class)
                .sheet("分时能耗")
                .doWrite(rows);
    }

    /**
     * 能耗数据导出：列随设备配置变化，使用动态表头，末列系统总表。
     */
    private void exportEnergyByDevice(AnalysisExportRequest request,
                                      HttpServletResponse response) throws IOException {
        EnergyByDeviceFilter filter = new EnergyByDeviceFilter();
        filter.setDeviceId(request.getDeviceId());
        filter.setGranularity(request.getGranularity());
        filter.setStartDate(request.getStartDate());
        filter.setEndDate(request.getEndDate());

        EnergyByDeviceMatrixVO matrix = energyByDeviceService.listForExport(filter);

        List<List<String>> head = new ArrayList<>(matrix.getColumns().size() + 1);
        head.add(List.of("时间"));
        for (EnergyDeviceColumnVO column : matrix.getColumns()) {
            head.add(List.of(column.getDeviceName()));
        }

        List<List<Object>> data = new ArrayList<>(matrix.getRecords().size());
        for (EnergyByDeviceRowVO row : matrix.getRecords()) {
            List<Object> line = new ArrayList<>(row.getValues().size() + 1);
            line.add(row.getTime());
            line.addAll(row.getValues());
            data.add(line);
        }

        prepareResponse(response, "能耗数据_"
                + filter.getStartDate().format(FILE_DATE_FORMAT) + "_"
                + filter.getEndDate().format(FILE_DATE_FORMAT) + ".xlsx");
        EasyExcel.write(response.getOutputStream())
                .head(head)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("能耗数据")
                .doWrite(data);
    }

    /**
     * 运行数据导出：时间 + 供热量 + 四路蒸汽流量，固定表头且带单位。
     */
    private void exportRunData(AnalysisExportRequest request,
                               HttpServletResponse response) throws IOException {
        RunDataFilter filter = new RunDataFilter();
        filter.setGranularity(request.getGranularity());
        filter.setStartDate(request.getStartDate());
        filter.setEndDate(request.getEndDate());

        List<RunDataExcelRow> rows = runDataService.listForExport(filter).stream()
                .map(RunDataExcelRow::from)
                .toList();

        prepareResponse(response, "运行数据_"
                + filter.getStartDate().format(FILE_DATE_FORMAT) + "_"
                + filter.getEndDate().format(FILE_DATE_FORMAT) + ".xlsx");
        EasyExcel.write(response.getOutputStream(), RunDataExcelRow.class)
                .sheet("运行数据")
                .doWrite(rows);
    }

    private void prepareResponse(HttpServletResponse response, String fileName) {
        String encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encodedName);
    }
}
