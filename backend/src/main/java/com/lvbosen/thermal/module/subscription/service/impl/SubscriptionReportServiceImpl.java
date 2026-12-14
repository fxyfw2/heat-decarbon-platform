package com.lvbosen.thermal.module.subscription.service.impl;

import com.lvbosen.thermal.module.analysis.TimeGranularity;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyFilter;
import com.lvbosen.thermal.module.analysis.energy.service.TimeSharingEnergyService;
import com.lvbosen.thermal.module.analysis.energy.vo.TimeSharingEnergyVO;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataFilter;
import com.lvbosen.thermal.module.analysis.run.service.RunDataService;
import com.lvbosen.thermal.module.analysis.run.vo.RunDataVO;
import com.lvbosen.thermal.module.carbon.service.CarbonQueryService;
import com.lvbosen.thermal.module.carbon.vo.CarbonBenchmarkVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonMonthPointVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonTrendVO;
import com.lvbosen.thermal.module.carbon.vo.CarbonYearlyVO;
import com.lvbosen.thermal.module.monitor.overview.OverviewPeriod;
import com.lvbosen.thermal.module.monitor.overview.service.OverviewService;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewVO;
import com.lvbosen.thermal.module.ops.health.dto.HealthQuery;
import com.lvbosen.thermal.module.ops.health.service.DeviceHealthQueryService;
import com.lvbosen.thermal.module.ops.health.vo.HealthDeviceVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthSummaryVO;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionPeriod;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionTemplate;
import com.lvbosen.thermal.module.subscription.service.SubscriptionReportService;
import com.lvbosen.thermal.module.subscription.support.ReportDocument;
import com.lvbosen.thermal.module.subscription.support.ReportValues;
import com.lvbosen.thermal.module.subscription.support.SubscriptionReportWindow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 订阅报表内容生成。
 *
 * <p>六类模板分别复用运行总览、分时能耗、运行数据、能效碳排与设备健康的查询服务，
 * 不在订阅模块重复实现统计口径；报表区间由订阅周期推导（见 {@link SubscriptionReportWindow}），
 * 运行总览模板沿用总览自身的统计锚点。</p>
 */
@Service
@RequiredArgsConstructor
public class SubscriptionReportServiceImpl implements SubscriptionReportService {

    private static final BigDecimal KILO = BigDecimal.valueOf(1000);

    private final OverviewService overviewService;

    private final CarbonQueryService carbonQueryService;

    private final DeviceHealthQueryService deviceHealthQueryService;

    private final RunDataService runDataService;

    private final TimeSharingEnergyService timeSharingEnergyService;

    @Override
    public ReportDocument build(MsgSubscription subscription) {
        SubscriptionTemplate template = SubscriptionTemplate.fromCode(subscription.getTemplateCode());
        SubscriptionPeriod period = SubscriptionPeriod.fromCode(subscription.getPeriodType());
        SubscriptionReportWindow window = SubscriptionReportWindow.of(period, LocalDate.now());
        return switch (template) {
            case OVERVIEW -> buildOverview(template, period, window);
            case STEAM -> buildSteam(template, window);
            case EFFICIENCY -> buildEfficiency(template);
            case ENERGY_SHARING -> buildEnergySharing(template, window);
            case CARBON -> buildCarbon(template);
            case HEALTH -> buildHealth(template);
        };
    }

    /**
     * 运行总览：三系统分项与合计，统计区间取总览的锚点区间。
     */
    private ReportDocument buildOverview(SubscriptionTemplate template, SubscriptionPeriod period,
                                        SubscriptionReportWindow window) {
        OverviewPeriod overviewPeriod = period == SubscriptionPeriod.MONTHLY
                ? OverviewPeriod.MONTH
                : OverviewPeriod.DAY;
        OverviewVO overview = overviewService.getOverview(overviewPeriod);
        String range = overview.getStartDate() == null || overview.getEndDate() == null
                ? window.label()
                : overview.getStartDate() + " ~ " + overview.getEndDate();

        List<ReportDocument.ReportItem> summary = new ArrayList<>();
        summary.add(new ReportDocument.ReportItem("统计区间", range));
        if (overview.getSaving() != null) {
            summary.add(new ReportDocument.ReportItem("总节能量",
                    ReportValues.number(overview.getSaving().getTotalTce(), 2, "tce")));
        }
        if (overview.getCarbon() != null) {
            summary.add(new ReportDocument.ReportItem("总减碳量",
                    ReportValues.number(overview.getCarbon().getTotalT(), 2, "tCO₂")));
        }
        if (overview.getRevenue() != null) {
            summary.add(new ReportDocument.ReportItem("总收益",
                    ReportValues.number(overview.getRevenue().getTotalWan(), 2, "万元")));
        }
        if (overview.getEfficiency() != null) {
            summary.add(new ReportDocument.ReportItem("系统能效 SCOP",
                    ReportValues.number(overview.getEfficiency().getScop(), 2)));
            summary.add(new ReportDocument.ReportItem("热泵 COP",
                    ReportValues.number(overview.getEfficiency().getHeatPumpCop(), 2)));
        }

        List<List<String>> rows = new ArrayList<>();
        if (overview.getSaving() != null && overview.getCarbon() != null && overview.getRevenue() != null) {
            rows.add(List.of("热泵系统",
                    ReportValues.number(overview.getSaving().getHeatPumpTce(), 2),
                    ReportValues.number(overview.getCarbon().getHeatPumpT(), 2),
                    ReportValues.number(overview.getRevenue().getHeatPumpWan(), 2)));
            rows.add(List.of("电锅炉系统",
                    ReportValues.number(overview.getSaving().getBoilerTce(), 2),
                    ReportValues.number(overview.getCarbon().getBoilerT(), 2),
                    ReportValues.number(overview.getRevenue().getBoilerWan(), 2)));
            rows.add(List.of("管网系统",
                    ReportValues.number(overview.getSaving().getPipeTce(), 2),
                    ReportValues.number(overview.getCarbon().getPipeT(), 2),
                    ReportValues.number(overview.getRevenue().getPipeWan(), 2)));
            rows.add(List.of("合计",
                    ReportValues.number(overview.getSaving().getTotalTce(), 2),
                    ReportValues.number(overview.getCarbon().getTotalT(), 2),
                    ReportValues.number(overview.getRevenue().getTotalWan(), 2)));
        }

        return new ReportDocument(template.getLabel() + "报表", range, summary,
                List.of("系统", "节能量（tce）", "减碳量（tCO₂）", "收益（万元）"), rows,
                "统计区间按运行总览的数据锚点日确定；合计等于三个系统分项之和。");
    }

    /**
     * 供汽报表：区间逐日供热量与四路蒸汽流量。
     */
    private ReportDocument buildSteam(SubscriptionTemplate template, SubscriptionReportWindow window) {
        RunDataFilter filter = new RunDataFilter();
        filter.setGranularity(TimeGranularity.DAY);
        filter.setStartDate(window.startDate());
        filter.setEndDate(window.endDate());
        List<RunDataVO> data = reversed(runDataService.listForExport(filter));

        BigDecimal heatTotal = BigDecimal.ZERO;
        BigDecimal producedTotal = BigDecimal.ZERO;
        BigDecimal usedTotal = BigDecimal.ZERO;
        List<List<String>> rows = new ArrayList<>(data.size());
        for (RunDataVO row : data) {
            heatTotal = add(heatTotal, row.getHeatSupplyGj());
            producedTotal = add(producedTotal, row.getHAreaFlowKg());
            usedTotal = add(usedTotal, row.getTerminalFlowKg());
            rows.add(List.of(
                    ReportValues.text(row.getTime()),
                    ReportValues.number(row.getHeatSupplyGj(), 2),
                    ReportValues.number(tons(row.getGAreaFlowKg()), 2),
                    ReportValues.number(tons(row.getHAreaFlowKg()), 2),
                    ReportValues.number(tons(row.getBoilerFlowKg()), 2),
                    ReportValues.number(tons(row.getTerminalFlowKg()), 2)));
        }

        List<ReportDocument.ReportItem> summary = List.of(
                new ReportDocument.ReportItem("取数区间", window.label()),
                new ReportDocument.ReportItem("供热量合计",
                        ReportValues.number(heatTotal, 2, "GJ")),
                new ReportDocument.ReportItem("生产汽量合计",
                        ReportValues.number(tons(producedTotal), 2, "t")),
                new ReportDocument.ReportItem("使用汽量合计",
                        ReportValues.number(tons(usedTotal), 2, "t")));

        return new ReportDocument(template.getLabel() + "报表", window.label(), summary,
                List.of("日期", "供热量（GJ）", "G 区蒸汽（t）", "H 区蒸汽（t）",
                        "锅炉产汽（t）", "末端使用（t）"),
                rows,
                "生产汽量取 H 区入口蒸汽流量，使用汽量取末端蒸汽流量，均按小时聚合后折算为吨。");
    }

    /**
     * 分时能耗：系统总表逐日五档电量。
     */
    private ReportDocument buildEnergySharing(SubscriptionTemplate template,
                                              SubscriptionReportWindow window) {
        TimeSharingEnergyFilter filter = new TimeSharingEnergyFilter();
        filter.setDeviceId(0L);
        filter.setGranularity(TimeGranularity.DAY);
        filter.setStartDate(window.startDate());
        filter.setEndDate(window.endDate());
        List<TimeSharingEnergyVO> data = reversed(timeSharingEnergyService.listForExport(filter));

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal sharpPeak = BigDecimal.ZERO;
        List<List<String>> rows = new ArrayList<>(data.size());
        for (TimeSharingEnergyVO row : data) {
            total = add(total, row.getTotalEnergy());
            sharpPeak = add(sharpPeak, row.getSharpEnergy());
            sharpPeak = add(sharpPeak, row.getPeakEnergy());
            rows.add(List.of(
                    ReportValues.text(row.getTime()),
                    ReportValues.number(row.getTotalEnergy(), 2),
                    ReportValues.number(row.getSharpEnergy(), 2),
                    ReportValues.number(row.getPeakEnergy(), 2),
                    ReportValues.number(row.getFlatEnergy(), 2),
                    ReportValues.number(row.getValleyEnergy(), 2),
                    ReportValues.number(row.getDeepValleyEnergy(), 2)));
        }

        List<ReportDocument.ReportItem> summary = List.of(
                new ReportDocument.ReportItem("取数区间", window.label()),
                new ReportDocument.ReportItem("总能耗", ReportValues.number(total, 2, "kWh")),
                new ReportDocument.ReportItem("尖峰电量", ReportValues.number(sharpPeak, 2, "kWh")));

        return new ReportDocument(template.getLabel() + "报表", window.label(), summary,
                List.of("日期", "总能耗（kWh）", "尖（kWh）", "峰（kWh）", "平（kWh）",
                        "谷（kWh）", "深谷（kWh）"),
                rows,
                "取系统总表（device_id = 0），总能耗等于五个分时档位之和；档位口径见 ADR-0003。");
    }

    /**
     * 系统能效：统计年度有数据的月份与行业均值/先进值。
     */
    private ReportDocument buildEfficiency(SubscriptionTemplate template) {
        CarbonYearlyVO yearly = carbonQueryService.yearly(null);
        CarbonBenchmarkVO benchmark = carbonQueryService.benchmark(yearly.getYear());
        List<CarbonMonthPointVO> months = benchmark.getMonths() == null
                ? List.of()
                : benchmark.getMonths().stream().filter(CarbonMonthPointVO::isHasData).toList();

        List<List<String>> rows = new ArrayList<>(months.size());
        for (CarbonMonthPointVO month : months) {
            rows.add(List.of(
                    ReportValues.text(month.getMonth()),
                    ReportValues.number(month.getSystemCop(), 2),
                    ReportValues.number(month.getIndustryAvgCop(), 2),
                    ReportValues.number(month.getIndustryAdvancedCop(), 2),
                    ReportValues.number(month.getWasteHeatGj(), 2)));
        }

        List<ReportDocument.ReportItem> summary = List.of(
                new ReportDocument.ReportItem("统计年度", String.valueOf(yearly.getYear())),
                new ReportDocument.ReportItem("数据月份", yearly.getMonthCount() + " 个月"),
                new ReportDocument.ReportItem("年度系统能效",
                        ReportValues.number(yearly.getSystemCop(), 2)),
                new ReportDocument.ReportItem("年度余热回收",
                        ReportValues.number(yearly.getWasteHeatGj(), 2, "GJ")));

        String periodLabel = yearly.getYear() + " 年累计";
        return new ReportDocument(template.getLabel() + "报表", periodLabel, summary,
                List.of("月份", "系统能效", "行业均值", "行业先进", "余热回收（GJ）"),
                rows,
                "年度系统能效按年度供热量与系统电量重算；行业均值/先进值为月度聚合时点的快照。");
    }

    /**
     * 能效碳排：年度四项指标与有数据月份的排放明细。
     */
    private ReportDocument buildCarbon(SubscriptionTemplate template) {
        CarbonYearlyVO yearly = carbonQueryService.yearly(null);
        CarbonTrendVO trend = carbonQueryService.trend(yearly.getYear());
        List<CarbonMonthPointVO> months = trend.getMonths() == null
                ? List.of()
                : trend.getMonths().stream().filter(CarbonMonthPointVO::isHasData).toList();

        List<List<String>> rows = new ArrayList<>(months.size());
        for (CarbonMonthPointVO month : months) {
            rows.add(List.of(
                    ReportValues.text(month.getMonth()),
                    ReportValues.number(month.getHeatGj(), 2),
                    ReportValues.number(month.getReductionT(), 2),
                    ReportValues.number(month.getBaseEmission(), 2),
                    ReportValues.number(month.getActualEmission(), 2)));
        }

        List<ReportDocument.ReportItem> summary = new ArrayList<>();
        summary.add(new ReportDocument.ReportItem("统计年度", String.valueOf(yearly.getYear())));
        summary.add(new ReportDocument.ReportItem("年度供热量",
                ReportValues.number(yearly.getHeatGj(), 2, "GJ")));
        summary.add(new ReportDocument.ReportItem("年度减碳量",
                ReportValues.number(yearly.getReductionT(), 2, "tCO₂")));
        summary.add(new ReportDocument.ReportItem("年度系统能效",
                ReportValues.number(yearly.getSystemCop(), 2)));
        summary.add(new ReportDocument.ReportItem("年度余热回收",
                ReportValues.number(yearly.getWasteHeatGj(), 2, "GJ")));
        if (yearly.getReductionTargetT() != null) {
            summary.add(new ReportDocument.ReportItem("年累计完成率",
                    ReportValues.percent(yearly.getReductionCompletionRate(), 1)));
        }

        return new ReportDocument(template.getLabel() + "报表", yearly.getYear() + " 年累计", summary,
                List.of("月份", "供热量（GJ）", "减碳量（tCO₂）", "基准排放（tCO₂）", "实际排放（tCO₂）"),
                rows,
                "减碳量 = 基准排放 − 实际排放，按排放因子口径计算；年度值等于各月之和。");
    }

    /**
     * 设备健康：最新评估快照与四项统计。
     */
    private ReportDocument buildHealth(SubscriptionTemplate template) {
        HealthQuery query = new HealthQuery();
        HealthSummaryVO healthSummary = deviceHealthQueryService.summary(query);
        List<HealthDeviceVO> devices = deviceHealthQueryService.list(query);

        List<List<String>> rows = new ArrayList<>(devices.size());
        for (HealthDeviceVO device : devices) {
            rows.add(List.of(
                    ReportValues.text(device.getDeviceName()),
                    ReportValues.text(device.getTypeName()),
                    ReportValues.number(device.getHealthScore(), 2),
                    ReportValues.text(device.getBandLabel()),
                    efficiency(device.getEfficiencyCurrent(), device.getEfficiencyUnit()),
                    efficiency(device.getEfficiencyRated(), device.getEfficiencyUnit()),
                    ReportValues.number(device.getRemainingLifeYears(), 1),
                    ReportValues.text(device.getSuggestion())));
        }

        String statDate = healthSummary.getStatDate() == null
                ? "最新评估"
                : "最新评估 " + healthSummary.getStatDate();
        List<ReportDocument.ReportItem> summary = List.of(
                new ReportDocument.ReportItem("评估日期", statDate),
                new ReportDocument.ReportItem("平均健康分",
                        ReportValues.number(healthSummary.getAverageScore(), 1)),
                new ReportDocument.ReportItem("低分设备", healthSummary.getLowScoreCount() + " 台"),
                new ReportDocument.ReportItem("待维护设备", healthSummary.getMaintenanceCount() + " 台"));

        return new ReportDocument(template.getLabel() + "报表", statDate, summary,
                List.of("设备", "类型", "健康分", "分级", "当前效率", "额定效率", "剩余寿命（年）", "运维建议"),
                rows,
                "健康分按设备类型规则每日评估，分级按当前阈值实时判定；剩余寿命为规则折算值。");
    }

    private static String efficiency(BigDecimal value, String unit) {
        if (value == null) {
            return "—";
        }
        String number = value.setScale(2, RoundingMode.HALF_UP).toPlainString();
        return "COP".equalsIgnoreCase(unit) ? number : number + (unit == null ? "" : unit);
    }

    private static BigDecimal tons(BigDecimal kilograms) {
        return kilograms == null ? null : kilograms.divide(KILO, 2, RoundingMode.HALF_UP);
    }

    private static BigDecimal add(BigDecimal total, BigDecimal value) {
        return value == null ? total : total.add(value);
    }

    private static <T> List<T> reversed(List<T> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        List<T> copy = new ArrayList<>(source);
        Collections.reverse(copy);
        return copy;
    }
}
