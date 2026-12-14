package com.lvbosen.thermal.module.carbon.support;

import com.lvbosen.thermal.module.carbon.vo.CarbonMonthPointVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonRadarDimensionVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonRadarVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonTrendVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonYearlyVO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 年度减碳报告的版面装配：表头与数据行直接取页面 VO，保证导出与页面同源。
 *
 * <p>报告包含三个工作表：年度指标、月度趋势（含基准/实际排放与能效对标）、能效雷达。
 * 无数据的月份保留行但数值留空，与页面断点口径一致。</p>
 */
public final class CarbonReportAssembler {

    private static final String FILE_PREFIX = "年度减碳报告-";

    private CarbonReportAssembler() {
    }

    public static String fileName(int year) {
        return FILE_PREFIX + year + ".xlsx";
    }

    public static List<List<String>> yearlyHead() {
        return List.of(List.of("指标"), List.of("数值"), List.of("单位"), List.of("说明"));
    }

    public static List<List<Object>> yearlyRows(CarbonYearlyVO yearly) {
        List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList("统计年度", yearly.getYear(), "年",
                "已聚合 " + yearly.getMonthCount() + " 个月"));
        rows.add(Arrays.asList("统计范围",
                formatRange(yearly.getStartMonth(), yearly.getEndMonth()), "", "有聚合数据的月份区间"));
        rows.add(Arrays.asList("年度供热量", yearly.getHeatGj(), "GJ", "各月供热量之和"));
        rows.add(Arrays.asList("年度减碳量", yearly.getReductionT(), "tCO₂",
                "基准排放 − 实际排放，各月之和"));
        rows.add(Arrays.asList("系统综合能效", yearly.getSystemCop(), "COP",
                "年度供热量 ÷（年度系统电量 × 0.0036）"));
        rows.add(Arrays.asList("余热回收贡献", yearly.getWasteHeatGj(), "GJ",
                "月度供热量 × 余热回收占比"));
        rows.add(Arrays.asList("年度减碳目标", yearly.getReductionTargetT(), "tCO₂",
                "取行业基准 REDUCTION 的目标值"));
        rows.add(Arrays.asList("年度减碳完成率", yearly.getReductionCompletionRate(), "%",
                "年累计减碳量 ÷ 年度目标 × 100"));
        return rows;
    }

    public static List<List<String>> trendHead() {
        return List.of(List.of("月份"), List.of("供热量(GJ)"), List.of("减碳量(tCO₂)"),
                List.of("基准排放(tCO₂)"), List.of("实际排放(tCO₂)"), List.of("系统能效"),
                List.of("行业均值"), List.of("行业先进"), List.of("余热回收(GJ)"));
    }

    public static List<List<Object>> trendRows(CarbonTrendVO trend) {
        List<List<Object>> rows = new ArrayList<>();
        for (CarbonMonthPointVO point : trend.getMonths()) {
            rows.add(Arrays.asList(point.getMonth(), point.getHeatGj(), point.getReductionT(),
                    point.getBaseEmission(), point.getActualEmission(), point.getSystemCop(),
                    point.getIndustryAvgCop(), point.getIndustryAdvancedCop(), point.getWasteHeatGj()));
        }
        return rows;
    }

    public static List<List<String>> radarHead() {
        return List.of(List.of("维度"), List.of("单位"), List.of("本月实际"), List.of("目标值"));
    }

    public static List<List<Object>> radarRows(CarbonRadarVO radar) {
        List<List<Object>> rows = new ArrayList<>();
        for (CarbonRadarDimensionVO dimension : radar.getDimensions()) {
            rows.add(Arrays.asList(dimension.getLabel(), dimension.getUnit(),
                    dimension.getActual(), dimension.getTarget()));
        }
        return rows;
    }

    private static String formatRange(String startMonth, String endMonth) {
        if (startMonth == null || endMonth == null) {
            return "无聚合数据";
        }
        return startMonth + " 至 " + endMonth;
    }
}
