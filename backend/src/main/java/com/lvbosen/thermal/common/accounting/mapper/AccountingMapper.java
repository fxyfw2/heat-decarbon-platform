package com.lvbosen.thermal.common.accounting.mapper;

import com.lvbosen.thermal.common.accounting.EnergyDayRow;
import com.lvbosen.thermal.common.accounting.PriceVersionRow;
import com.lvbosen.thermal.common.accounting.RunDayRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 核算公共取数：电量、运行与电价。
 *
 * <p>运行总览与结算试算共用这三条查询，保证同一区间在两个页面取到同一份事实数据。
 * 电量取 {@code stat_energy_sharing_daily}，热量与汽量取 {@code stat_run_data} 的小时行，
 * 电价取 {@code cfg_electricity_price} 的全部启用版本后按日匹配。</p>
 */
@Mapper
public interface AccountingMapper {

    /**
     * 按日期与设备类型汇总五档电量；系统总表行（device_id = 0）不参与，避免重复计算。
     */
    @Select("""
            SELECT d.stat_date AS statDate,
                   t.type_code AS typeCode,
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
    List<EnergyDayRow> selectDailyEnergy(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    /**
     * 按日期汇总热泵供热量与三路蒸汽流量；时间范围左闭右开。
     */
    @Select("""
            SELECT DATE(stat_time) AS statDate,
                   SUM(heat_supply_gj) AS heatSupplyGj,
                   SUM(boiler_flow_kg) AS boilerFlowKg,
                   SUM(h_area_flow_kg) AS hAreaFlowKg,
                   SUM(terminal_flow_kg) AS terminalFlowKg
            FROM stat_run_data
            WHERE deleted = 0
              AND granularity = 'HOUR'
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            GROUP BY DATE(stat_time)
            ORDER BY statDate
            """)
    List<RunDayRow> selectDailyRun(@Param("startTime") LocalDateTime startTime,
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
    List<PriceVersionRow> selectPrices(@Param("startMonth") String startMonth,
                                       @Param("endMonth") String endMonth);

    /**
     * 最新有电量聚合的日期；演示数据过期时作为统计锚点回退。
     */
    @Select("""
            SELECT MAX(stat_date)
            FROM stat_energy_sharing_daily
            WHERE deleted = 0
            """)
    LocalDate selectLatestStatDate();

    /**
     * 最新同时具备电量日聚合与运行小时数据的日期；结算试算默认区间以此为锚点，
     * 避免默认区间落在只有一侧数据的日期上。任一数据源为空时返回 {@code null}。
     */
    @Select("""
            SELECT LEAST(
                (SELECT MAX(stat_date) FROM stat_energy_sharing_daily WHERE deleted = 0),
                (SELECT MAX(DATE(stat_time)) FROM stat_run_data
                 WHERE deleted = 0 AND granularity = 'HOUR')
            )
            """)
    LocalDate selectLatestCompleteDate();
}
