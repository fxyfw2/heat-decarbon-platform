package com.lvbosen.thermal.module.carbon.service;

import com.lvbosen.thermal.module.carbon.vo.CarbonBenchmarkVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonTrendVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonYearlyVO;

/**
 * 能效碳排查询服务：年度指标、月度趋势与对标数据。
 *
 * <p>三类数据全部读取月度聚合表，年度值只做求和与重算，不在查询时重新扫描日数据，
 * 因此同一份月度聚合在指标卡、趋势图与导出报告中始终一致。</p>
 */
public interface CarbonQueryService {

    /**
     * 四项年度指标；{@code year} 为空时取最新有电量聚合的年份。
     */
    CarbonYearlyVO yearly(Integer year);

    /**
     * 统计年度 1 至 12 月的供热量、减碳量与排放点位。
     */
    CarbonTrendVO trend(Integer year);

    /**
     * 12 个月能效对标与当月四维雷达。
     */
    CarbonBenchmarkVO benchmark(Integer year);
}
