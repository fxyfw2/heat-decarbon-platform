package com.lvbosen.thermal.module.monitor.overview.mapper;

import com.lvbosen.thermal.module.monitor.overview.dto.OverviewBenchmarkRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewDailyEnergyRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewDailyRunRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewHealthRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewPriceRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 运行总览指标取数。
 *
 * <p>三组指标的分子分母来自与数据分析页相同的聚合表：电量取
 * {@code stat_energy_sharing_daily}（按日期与设备类型汇总五档电量），热量与汽量取
 * {@code stat_run_data} 的小时行（避免依赖当日尚未生成的日行）。电价按日匹配生效版本，
 * 基准取 {@code cfg_industry_benchmark}，电锅炉效率取 {@code ops_device_health} 的最新评估。
 * 总览不新建聚合表，也不直接扫描测点历史值。</p>
 */
@Mapper
public interface OverviewMapper {

    /**
     * 按日期与设备类型汇总五档电量；系统总表行（device_id = 0）不参与，避免重复计算。
     */
    @Select("""
            SELECT d.stat_date AS statDate,
                   t.type_code AS typeCode,
                   SUM(d.total_energy) AS totalEnergy,
                   SUM(d.sharp_energy) AS sharpEnergy,
                   SUM(d.peak_energy) AS peakEnergy,
                   SUM(d.flat_energy) AS flatEnergy,
                   SUM(d.valley_energy) AS valleyEnergy,
                   SUM(d.deep_valley_energy) AS deepValleyEnergy
            FROM stat_energy_sharing_daily d
            INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
            INNER JOIN dev_device_type t ON t.id = dev.type_id AND t.deleted = 0
            WHERE d.deleted = 0
              AND d.device_id > 0
              AND d.stat_date >= #{startDate}
              AND d.stat_date <= #{endDate}
            GROUP BY d.stat_date, t.type_code
            ORDER BY d.stat_date
            """)
    List<OverviewDailyEnergyRow> selectDailyEnergy(@Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    /**
     * 按日期汇总热泵供热量与两路蒸汽流量；时间范围左闭右开。
     */
    @Select("""
            SELECT DATE(stat_time) AS statDate,
                   SUM(heat_supply_gj) AS heatSupplyGj,
                   SUM(boiler_flow_kg) AS boilerFlowKg,
                   SUM(h_area_flow_kg) AS hAreaFlowKg
            FROM stat_run_data
            WHERE deleted = 0
              AND granularity = 'HOUR'
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            GROUP BY DATE(stat_time)
            ORDER BY statDate
            """)
    List<OverviewDailyRunRow> selectDailyRun(@Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);

    /**
     * 查询区间覆盖月份的全部有效电价版本，供逐日匹配“生效日期不晚于当日”的价格。
     */
    @Select("""
            SELECT price_month AS priceMonth,
                   effective_date AS effectiveDate,
                   sharp_price AS sharpPrice,
                   peak_price AS peakPrice,
                   flat_price AS flatPrice,
                   valley_price AS valleyPrice,
                   deep_valley_price AS deepValleyPrice
            FROM cfg_electricity_price
            WHERE deleted = 0
              AND status = 1
              AND price_month >= #{startMonth}
              AND price_month <= #{endMonth}
            ORDER BY price_month, effective_date
            """)
    List<OverviewPriceRow> selectPrices(@Param("startMonth") String startMonth,
                                        @Param("endMonth") String endMonth);

    /**
     * 查询指定年份的全部行业能效基准，指标编码在服务层筛选。
     */
    @Select("""
            SELECT metric_code AS metricCode,
                   industry_avg AS industryAvg,
                   industry_advanced AS industryAdvanced,
                   target_value AS targetValue
            FROM cfg_industry_benchmark
            WHERE deleted = 0
              AND benchmark_year = #{benchmarkYear}
            """)
    List<OverviewBenchmarkRow> selectBenchmarks(@Param("benchmarkYear") int benchmarkYear);

    /**
     * 取指定设备最新一次健康评估的效率；按设备编码定位关键机组，避免辅机覆盖主机数据。
     */
    @Select("""
            SELECT h.efficiency_current AS efficiencyCurrent,
                   h.efficiency_rated AS efficiencyRated,
                   h.assess_date AS assessDate
            FROM ops_device_health h
            INNER JOIN dev_device d ON d.id = h.device_id AND d.deleted = 0
            WHERE h.deleted = 0
              AND d.device_code = #{deviceCode}
            ORDER BY h.assess_date DESC, h.id DESC
            LIMIT 1
            """)
    OverviewHealthRow selectLatestHealth(@Param("deviceCode") String deviceCode);

    /**
     * 最新有电量聚合的日期；演示数据过期时作为统计锚点回退。
     */
    @Select("""
            SELECT MAX(stat_date)
            FROM stat_energy_sharing_daily
            WHERE deleted = 0
            """)
    LocalDate selectLatestStatDate();
}
