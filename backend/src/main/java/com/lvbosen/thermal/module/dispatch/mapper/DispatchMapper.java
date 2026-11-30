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
}
