package com.lvbosen.thermal.module.analysis.run.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.module.analysis.TimeGranularity;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataFilter;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataQuery;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataRow;
import com.lvbosen.thermal.module.analysis.run.dto.RunSteamSumRow;
import com.lvbosen.thermal.module.analysis.run.mapper.RunDataMapper;
import com.lvbosen.thermal.module.analysis.run.service.RunDataService;
import com.lvbosen.thermal.module.analysis.run.vo.RunDataVO;
import com.lvbosen.thermal.module.analysis.run.vo.RunSteamSummaryVO;
import com.lvbosen.thermal.module.analysis.support.TimeFormats;
import com.lvbosen.thermal.module.analysis.support.TimeRanges;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 运行数据查询服务实现。
 *
 * <p>时/日/月三种粒度均读取 {@code stat_run_data}，时间范围按粒度取自然日或自然月。
 * 时间展示随粒度变化：时粒度到小时，日粒度到日，月粒度到月；数值保持聚合表的原始精度，
 * 由前端统一格式化。</p>
 */
@Service
@RequiredArgsConstructor
public class RunDataServiceImpl implements RunDataService {

    private final RunDataMapper runDataMapper;

    @Override
    public PageResult<RunDataVO> page(RunDataQuery query) {
        TimeRanges.validate(query.getStartDate(), query.getEndDate(), query.getGranularity());
        TimeGranularity granularity = TimeRanges.normalize(query.getGranularity());

        IPage<RunDataRow> page = runDataMapper.pagePeriods(
                new Page<>(query.getPageNum(), query.getPageSize()),
                granularity.name(),
                TimeRanges.startTime(query.getStartDate(), granularity),
                TimeRanges.endTime(query.getEndDate(), granularity));
        List<RunDataVO> records = page.getRecords().stream()
                .map(row -> toVO(row, granularity))
                .toList();
        return PageResult.of(query.getPageNum(), query.getPageSize(), page.getTotal(), records);
    }

    @Override
    public List<RunDataVO> listForExport(RunDataFilter filter) {
        TimeRanges.validate(filter.getStartDate(), filter.getEndDate(), filter.getGranularity());
        TimeGranularity granularity = TimeRanges.normalize(filter.getGranularity());

        return runDataMapper.listPeriods(
                        granularity.name(),
                        TimeRanges.startTime(filter.getStartDate(), granularity),
                        TimeRanges.endTime(filter.getEndDate(), granularity)).stream()
                .map(row -> toVO(row, granularity))
                .toList();
    }

    @Override
    public RunSteamSummaryVO summarizeSteam(LocalDate startDate, LocalDate endDate) {
        TimeRanges.requireOrdered(startDate, endDate);

        RunSteamSumRow sum = runDataMapper.sumSteamByRange(
                startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        RunSteamSummaryVO vo = new RunSteamSummaryVO();
        vo.setProducedSteamT(sum == null ? BigDecimal.ZERO : sum.getProducedSteamT());
        vo.setUsedSteamT(sum == null ? BigDecimal.ZERO : sum.getUsedSteamT());
        return vo;
    }

    private RunDataVO toVO(RunDataRow row, TimeGranularity granularity) {
        RunDataVO vo = new RunDataVO();
        vo.setTime(TimeFormats.format(row.getStatTime(), granularity));
        vo.setHeatSupplyGj(row.getHeatSupplyGj());
        vo.setGAreaFlowKg(row.getGAreaFlowKg());
        vo.setHAreaFlowKg(row.getHAreaFlowKg());
        vo.setBoilerFlowKg(row.getBoilerFlowKg());
        vo.setTerminalFlowKg(row.getTerminalFlowKg());
        return vo;
    }
}
