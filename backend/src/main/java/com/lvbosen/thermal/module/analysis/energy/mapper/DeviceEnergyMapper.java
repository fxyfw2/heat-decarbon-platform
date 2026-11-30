package com.lvbosen.thermal.module.analysis.energy.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lvbosen.thermal.module.analysis.energy.dto.DeviceEnergyPeriodRow;
import com.lvbosen.thermal.module.analysis.energy.dto.DeviceEnergyValueRow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备能耗宽表数据访问。
 *
 * <p>{@code stat_device_energy} 是能耗数据页的唯一数据源，按 HOUR / DAY / MONTH
 * 三种粒度各存一份设备能耗。聚合表属于派生数据，重算前按粒度与时间范围物理删除，
 * 避免唯一键 {@code (granularity, stat_time, device_id)} 冲突。系统总表不落库，
 * 由查询服务对设备行实时求和，保证“总表 = 各分表之和”。</p>
 */
@Mapper
public interface DeviceEnergyMapper {

    /**
     * 时间桶去重查询；分页与导出共用，按时间倒序。
     */
    String PERIOD_SELECT = """
            SELECT stat_time AS period
            FROM stat_device_energy
            WHERE deleted = 0
              AND granularity = #{granularity}
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            GROUP BY stat_time
            ORDER BY stat_time DESC
            """;

    /**
     * 按粒度删除指定时间范围内的派生行；时间范围左闭右开。
     */
    @Delete("""
            DELETE FROM stat_device_energy
            WHERE granularity = #{granularity}
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            """)
    int deleteByRange(@Param("granularity") String granularity,
                      @Param("startTime") LocalDateTime startTime,
                      @Param("endTime") LocalDateTime endTime);

    /**
     * 从测点历史值按小时与设备汇总；只写入配置了电量测点且未删除的设备。
     */
    @Insert("""
            INSERT INTO stat_device_energy
                (granularity, stat_time, device_id, device_code, device_name, energy_value, unit,
                 create_by, create_time, update_by, update_time, deleted)
            SELECT 'HOUR',
                   DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR),
                   p.device_id,
                   MAX(d.device_code),
                   MAX(d.device_name),
                   SUM(v.point_value),
                   'kWh', 0, NOW(), 0, NOW(), 0
            FROM ts_point_value v
            INNER JOIN dev_point p ON p.id = v.point_id AND p.deleted = 0 AND p.point_type = 'ENERGY'
            INNER JOIN dev_device d ON d.id = p.device_id AND d.deleted = 0
            WHERE v.deleted = 0
              AND v.ts >= #{startTime}
              AND v.ts < #{endTime}
            GROUP BY DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR), p.device_id
            """)
    int insertHourly(@Param("startTime") LocalDateTime startTime,
                     @Param("endTime") LocalDateTime endTime);

    /**
     * 从分时能耗日聚合表抄写设备日总能耗；必须在该日聚合完成后调用。
     */
    @Insert("""
            INSERT INTO stat_device_energy
                (granularity, stat_time, device_id, device_code, device_name, energy_value, unit,
                 create_by, create_time, update_by, update_time, deleted)
            SELECT 'DAY',
                   d.stat_date,
                   d.device_id,
                   dev.device_code,
                   d.device_name,
                   d.total_energy,
                   d.unit,
                   0, NOW(), 0, NOW(), 0
            FROM stat_energy_sharing_daily d
            INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
            WHERE d.deleted = 0
              AND d.device_id > 0
              AND d.stat_date = #{statDate}
            """)
    int insertDaily(@Param("statDate") LocalDate statDate);

    /**
     * 从分时能耗月聚合表抄写设备月总能耗；必须在该月聚合完成后调用。
     */
    @Insert("""
            INSERT INTO stat_device_energy
                (granularity, stat_time, device_id, device_code, device_name, energy_value, unit,
                 create_by, create_time, update_by, update_time, deleted)
            SELECT 'MONTH',
                   STR_TO_DATE(CONCAT(d.stat_month, '-01'), '%Y-%m-%d'),
                   d.device_id,
                   dev.device_code,
                   d.device_name,
                   d.total_energy,
                   d.unit,
                   0, NOW(), 0, NOW(), 0
            FROM stat_energy_sharing_monthly d
            INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
            WHERE d.deleted = 0
              AND d.device_id > 0
              AND d.stat_month = #{statMonth}
            """)
    int insertMonthly(@Param("statMonth") String statMonth);

    @Select(PERIOD_SELECT)
    IPage<DeviceEnergyPeriodRow> pagePeriods(IPage<DeviceEnergyPeriodRow> page,
                                             @Param("granularity") String granularity,
                                             @Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);

    @Select(PERIOD_SELECT)
    List<DeviceEnergyPeriodRow> listPeriods(@Param("granularity") String granularity,
                                            @Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    @Select("""
            SELECT stat_time AS statTime,
                   device_id AS deviceId,
                   energy_value AS energy
            FROM stat_device_energy
            WHERE deleted = 0
              AND granularity = #{granularity}
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            """)
    List<DeviceEnergyValueRow> listValues(@Param("granularity") String granularity,
                                          @Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime);
}
