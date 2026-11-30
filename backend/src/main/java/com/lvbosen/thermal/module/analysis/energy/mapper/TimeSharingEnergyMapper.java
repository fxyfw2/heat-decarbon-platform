package com.lvbosen.thermal.module.analysis.energy.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyAggregateRow;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyBucketRow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 分时能耗查询与聚合数据访问。
 *
 * <p>档位口径为项目固定分时时段（见 ADR-0003）：深谷 00:00-03:00；
 * 谷 03:00-08:00 与 23:00-24:00；平 08:00-11:00、15:00-17:00、21:00-23:00；
 * 峰 11:00-15:00、17:00-19:00；尖 19:00-21:00。所有查询与聚合共用
 * {@link #BUCKET_COLUMNS}，避免同一口径散落在多处。</p>
 */
@Mapper
public interface TimeSharingEnergyMapper {

    /**
     * 五个档位的聚合列；依赖别名 v 指向 ts_point_value。左闭右开，覆盖完整 24 小时。
     */
    String BUCKET_COLUMNS = """
            SUM(CASE WHEN HOUR(v.ts) IN (19, 20) THEN v.point_value ELSE 0 END) AS sharpEnergy,
            SUM(CASE WHEN HOUR(v.ts) BETWEEN 11 AND 14 OR HOUR(v.ts) BETWEEN 17 AND 18 THEN v.point_value ELSE 0 END) AS peakEnergy,
            SUM(CASE WHEN HOUR(v.ts) BETWEEN 8 AND 10 OR HOUR(v.ts) BETWEEN 15 AND 16 OR HOUR(v.ts) BETWEEN 21 AND 22 THEN v.point_value ELSE 0 END) AS flatEnergy,
            SUM(CASE WHEN HOUR(v.ts) BETWEEN 3 AND 7 OR HOUR(v.ts) = 23 THEN v.point_value ELSE 0 END) AS valleyEnergy,
            SUM(CASE WHEN HOUR(v.ts) BETWEEN 0 AND 2 THEN v.point_value ELSE 0 END) AS deepValleyEnergy
            """;

    String HOURLY_SELECT = """
            SELECT DATE_FORMAT(v.ts, '%Y-%m-%d %H:00') AS period,
            """ + BUCKET_COLUMNS + """
            FROM ts_point_value v
            INNER JOIN dev_point p ON p.id = v.point_id AND p.deleted = 0 AND p.point_type = 'ENERGY'
            WHERE v.deleted = 0
              AND v.ts >= #{startTime}
              AND v.ts < #{endTime}
              AND (#{deviceId} = 0 OR p.device_id = #{deviceId})
            GROUP BY DATE_FORMAT(v.ts, '%Y-%m-%d %H:00')
            """;

    String DAILY_SELECT = """
            SELECT DATE_FORMAT(stat_date, '%Y-%m-%d') AS period,
                   sharp_energy AS sharpEnergy,
                   peak_energy AS peakEnergy,
                   flat_energy AS flatEnergy,
                   valley_energy AS valleyEnergy,
                   deep_valley_energy AS deepValleyEnergy
            FROM stat_energy_sharing_daily
            WHERE deleted = 0
              AND device_id = #{deviceId}
              AND stat_date BETWEEN #{startDate} AND #{endDate}
            """;

    String MONTHLY_SELECT = """
            SELECT stat_month AS period,
                   sharp_energy AS sharpEnergy,
                   peak_energy AS peakEnergy,
                   flat_energy AS flatEnergy,
                   valley_energy AS valleyEnergy,
                   deep_valley_energy AS deepValleyEnergy
            FROM stat_energy_sharing_monthly
            WHERE deleted = 0
              AND device_id = #{deviceId}
              AND stat_month BETWEEN #{startMonth} AND #{endMonth}
            """;

    @Select(HOURLY_SELECT + " ORDER BY MIN(v.ts) DESC")
    IPage<EnergyBucketRow> pageHourly(IPage<EnergyBucketRow> page,
                                      @Param("deviceId") long deviceId,
                                      @Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime);

    @Select(HOURLY_SELECT + " ORDER BY MIN(v.ts) DESC")
    List<EnergyBucketRow> listHourly(@Param("deviceId") long deviceId,
                                     @Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);

    @Select(DAILY_SELECT + " ORDER BY stat_date DESC")
    IPage<EnergyBucketRow> pageDaily(IPage<EnergyBucketRow> page,
                                     @Param("deviceId") long deviceId,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);

    @Select(DAILY_SELECT + " ORDER BY stat_date DESC")
    List<EnergyBucketRow> listDaily(@Param("deviceId") long deviceId,
                                    @Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);

    @Select(MONTHLY_SELECT + " ORDER BY stat_month DESC")
    IPage<EnergyBucketRow> pageMonthly(IPage<EnergyBucketRow> page,
                                       @Param("deviceId") long deviceId,
                                       @Param("startMonth") String startMonth,
                                       @Param("endMonth") String endMonth);

    @Select(MONTHLY_SELECT + " ORDER BY stat_month DESC")
    List<EnergyBucketRow> listMonthly(@Param("deviceId") long deviceId,
                                      @Param("startMonth") String startMonth,
                                      @Param("endMonth") String endMonth);

    /**
     * 从测点历史值按日与设备聚合五个档位；系统总表由服务层汇总，不在 SQL 中重复计算。
     */
    @Select("""
            SELECT p.device_id AS deviceId,
                   MAX(d.device_name) AS deviceName,
                   DATE_FORMAT(v.ts, '%Y-%m-%d') AS period,
            """ + BUCKET_COLUMNS + """
            FROM ts_point_value v
            INNER JOIN dev_point p ON p.id = v.point_id AND p.deleted = 0 AND p.point_type = 'ENERGY'
            INNER JOIN dev_device d ON d.id = p.device_id AND d.deleted = 0
            WHERE v.deleted = 0
              AND v.ts >= #{startTime}
              AND v.ts < #{endTime}
            GROUP BY p.device_id, DATE_FORMAT(v.ts, '%Y-%m-%d')
            """)
    List<EnergyAggregateRow> aggregateDaily(@Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    /**
     * 从日聚合表按月与设备汇总，排除 device_id = 0 的系统总表行，避免重复累计。
     */
    @Select("""
            SELECT device_id AS deviceId,
                   MAX(device_name) AS deviceName,
                   DATE_FORMAT(stat_date, '%Y-%m') AS period,
                   SUM(sharp_energy) AS sharpEnergy,
                   SUM(peak_energy) AS peakEnergy,
                   SUM(flat_energy) AS flatEnergy,
                   SUM(valley_energy) AS valleyEnergy,
                   SUM(deep_valley_energy) AS deepValleyEnergy
            FROM stat_energy_sharing_daily
            WHERE deleted = 0
              AND device_id > 0
              AND stat_date >= #{startDate}
              AND stat_date < #{endDate}
            GROUP BY device_id, DATE_FORMAT(stat_date, '%Y-%m')
            """)
    List<EnergyAggregateRow> aggregateMonthly(@Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    @Insert("""
            INSERT INTO stat_energy_sharing_daily
                (stat_date, device_id, device_name, total_energy, sharp_energy, peak_energy,
                 flat_energy, valley_energy, deep_valley_energy, unit,
                 create_by, create_time, update_by, update_time, deleted)
            VALUES
                (#{row.period}, #{row.deviceId}, #{row.deviceName},
                 (#{row.sharpEnergy} + #{row.peakEnergy} + #{row.flatEnergy}
                  + #{row.valleyEnergy} + #{row.deepValleyEnergy}),
                 #{row.sharpEnergy}, #{row.peakEnergy}, #{row.flatEnergy},
                 #{row.valleyEnergy}, #{row.deepValleyEnergy},
                 'kWh', 0, NOW(), 0, NOW(), 0)
            """)
    int insertDaily(@Param("row") EnergyAggregateRow row);

    @Insert("""
            INSERT INTO stat_energy_sharing_monthly
                (stat_month, device_id, device_name, total_energy, sharp_energy, peak_energy,
                 flat_energy, valley_energy, deep_valley_energy, unit,
                 create_by, create_time, update_by, update_time, deleted)
            VALUES
                (#{row.period}, #{row.deviceId}, #{row.deviceName},
                 (#{row.sharpEnergy} + #{row.peakEnergy} + #{row.flatEnergy}
                  + #{row.valleyEnergy} + #{row.deepValleyEnergy}),
                 #{row.sharpEnergy}, #{row.peakEnergy}, #{row.flatEnergy},
                 #{row.valleyEnergy}, #{row.deepValleyEnergy},
                 'kWh', 0, NOW(), 0, NOW(), 0)
            """)
    int insertMonthly(@Param("row") EnergyAggregateRow row);

    /**
     * 聚合表是派生数据，重算前物理删除当日/当月结果，避免逻辑删除行与唯一键冲突。
     */
    @Delete("DELETE FROM stat_energy_sharing_daily WHERE stat_date = #{statDate}")
    int deleteDaily(@Param("statDate") LocalDate statDate);

    @Delete("DELETE FROM stat_energy_sharing_monthly WHERE stat_month = #{statMonth}")
    int deleteMonthly(@Param("statMonth") String statMonth);
}
