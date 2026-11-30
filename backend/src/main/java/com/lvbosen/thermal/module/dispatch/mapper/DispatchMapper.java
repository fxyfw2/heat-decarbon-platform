package com.lvbosen.thermal.module.dispatch.mapper;

import com.lvbosen.thermal.module.dispatch.dto.DispatchRunRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优化调度取数：运行数据小时行与蓄热液位测点。
 *
 * <p>负荷口径与运行数据页同源，直接读取 {@code stat_run_data} 的小时行，
 * 不扫描测点历史值，避免同一页面出现两套热量口径。</p>
 */
@Mapper
public interface DispatchMapper {

    /**
     * 查询时间区间内的运行数据小时行，区间左闭右开。
     */
    @Select("""
            SELECT DATE(stat_time) AS statDate,
                   HOUR(stat_time) AS statHour,
                   heat_supply_gj AS heatSupplyGj,
                   g_area_flow_kg AS gAreaFlowKg,
                   h_area_flow_kg AS hAreaFlowKg
            FROM stat_run_data
            WHERE deleted = 0
              AND granularity = 'HOUR'
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            ORDER BY stat_time
            """)
    List<DispatchRunRow> selectHourlyRun(@Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);

    /**
     * 取指定编码测点的最新值；未采集时返回 {@code null}。
     */
    @Select("""
            SELECT l.point_value
            FROM ts_point_latest l
            INNER JOIN dev_point p ON p.id = l.point_id AND p.deleted = 0
            WHERE l.deleted = 0
              AND p.point_code = #{pointCode}
            ORDER BY l.ts DESC, l.id DESC
            LIMIT 1
            """)
    BigDecimal selectLatestPointValue(@Param("pointCode") String pointCode);

    /**
     * 取某类设备的最大额定容量，热泵用于约束峰段可承担热量，电锅炉用于约束联合运行产汽量。
     * <p>热泵台账的 {@code rated_capacity} 为 kW，电锅炉为 t/h，由调用方按设备类型解释单位。</p>
     */
    @Select("""
            SELECT MAX(d.rated_capacity)
            FROM dev_device d
            INNER JOIN dev_device_type t ON t.id = d.type_id AND t.deleted = 0
            WHERE d.deleted = 0
              AND t.type_code = #{typeCode}
            """)
    BigDecimal selectMaxRatedCapacityByType(@Param("typeCode") String typeCode);

    /**
     * 取某类设备的最大额定功率（kW），余热回收机组用于约束可回收热量。
     */
    @Select("""
            SELECT MAX(d.rated_power)
            FROM dev_device d
            INNER JOIN dev_device_type t ON t.id = d.type_id AND t.deleted = 0
            WHERE d.deleted = 0
              AND t.type_code = #{typeCode}
            """)
    BigDecimal selectMaxRatedPowerByType(@Param("typeCode") String typeCode);

    /**
     * 按设备编码取额定功率（kW），电锅炉停运收益按辅机功率估算。
     */
    @Select("""
            SELECT d.rated_power
            FROM dev_device d
            WHERE d.deleted = 0
              AND d.device_code = #{deviceCode}
            ORDER BY d.id
            LIMIT 1
            """)
    BigDecimal selectRatedPowerByDeviceCode(@Param("deviceCode") String deviceCode);
}
