package com.lvbosen.thermal.module.analysis.run.service;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataFilter;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataQuery;
import com.lvbosen.thermal.module.analysis.run.vo.RunDataVO;
import com.lvbosen.thermal.module.analysis.run.vo.RunSteamSummaryVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 运行数据查询服务。
 */
public interface RunDataService {

    /**
     * 按粒度与日期区间分页查询运行数据。
     */
    PageResult<RunDataVO> page(RunDataQuery query);

    /**
     * 按当前筛选条件导出全部行（不分页）。
     */
    List<RunDataVO> listForExport(RunDataFilter filter);

    /**
     * 汇总日期区间内的生产汽量与使用汽量，供管网损耗计算取数。
     */
    RunSteamSummaryVO summarizeSteam(LocalDate startDate, LocalDate endDate);
}
