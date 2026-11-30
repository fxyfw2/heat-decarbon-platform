package com.lvbosen.thermal.module.analysis.run.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lvbosen.thermal.module.analysis.run.dto.RunDataRow;
import com.lvbosen.thermal.module.analysis.run.dto.RunSteamSumRow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 运行数据查询与聚合数据访问。
 *
 * <p>{@code stat_run_data} 按 HOUR / DAY / MONTH 三种粒度各存一份汇总值，
 * 热泵供热量与四路蒸汽流量取自测点历史值的区间量。参与聚合的测点位号固定为：
 * {@code HEAT.HP001.GJ}（热泵热量，GJ）、{@code FLOW.G.001}（G 区蒸汽，kg）、
 * {@code FLOW.H.001}（H 区蒸汽，kg）、{@code FLOW.EB001.001}（电极蒸汽锅炉产汽，kg）、
 * {@code FLOW.TERM.001}（末端蒸汽，kg），与 {@code db/data.sql} 的种子测点一致。</p>
 *
 * <p>聚合表属于派生数据，重算前按粒度与时间范围物理删除再写入，避免唯一键
 * {@code (granularity, stat_time)} 冲突。生产汽量取 H 区入口流量、使用汽量取末端流量，
 * 二者均除以 1000 折算为吨，供对账的管网损耗计算直接取数。</p>
 */
@Mapper
public interface RunDataMapper {

    /**
     * 运行数据展示列；查询与 VO 字段一一对应。
     */
    String RUN_COLUMNS = """
            stat_time AS statTime,
            heat_supply_gj AS heatSupplyGj,
            g_area_flow_kg AS gAreaFlowKg,
            h_area_flow_kg AS hAreaFlowKg,
            boiler_flow_kg AS boilerFlowKg,
            terminal_flow_kg AS terminalFlowKg
            """;

    String PERIOD_SELECT = """
            SELECT
            """ + RUN_COLUMNS + """
            FROM stat_run_data
            WHERE deleted = 0
              AND granularity = #{granularity}
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            ORDER BY stat_time DESC
            """;

    /**
     * 按粒度删除指定时间范围内的派生行；时间范围左闭右开。
     */
    @Delete("""
            DELETE FROM stat_run_data
            WHERE granularity = #{granularity}
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            """)
    int deleteByRange(@Param("granularity") String granularity,
                      @Param("startTime") LocalDateTime startTime,
                      @Param("endTime") LocalDateTime endTime);

    /**
     * 从测点历史值按小时汇总五路计量；未参与的测点不计入。
     */
    @Insert("""
            INSERT INTO stat_run_data
                (granularity, stat_time, heat_supply_gj, g_area_flow_kg, h_area_flow_kg,
                 boiler_flow_kg, terminal_flow_kg, produced_steam_t, used_steam_t,
                 create_by, create_time, update_by, update_time, deleted)
            SELECT 'HOUR',
                   t.statTime,
                   t.heatSupplyGj,
                   t.gAreaFlowKg,
                   t.hAreaFlowKg,
                   t.boilerFlowKg,
                   t.terminalFlowKg,
                   ROUND(t.hAreaFlowKg / 1000, 4),
                   ROUND(t.terminalFlowKg / 1000, 4),
                   0, NOW(), 0, NOW(), 0
            FROM (
                SELECT DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR) AS statTime,
                       SUM(CASE WHEN p.point_code = 'HEAT.HP001.GJ' THEN v.point_value ELSE 0 END) AS heatSupplyGj,
                       SUM(CASE WHEN p.point_code = 'FLOW.G.001' THEN v.point_value ELSE 0 END) AS gAreaFlowKg,
                       SUM(CASE WHEN p.point_code = 'FLOW.H.001' THEN v.point_value ELSE 0 END) AS hAreaFlowKg,
                       SUM(CASE WHEN p.point_code = 'FLOW.EB001.001' THEN v.point_value ELSE 0 END) AS boilerFlowKg,
                       SUM(CASE WHEN p.point_code = 'FLOW.TERM.001' THEN v.point_value ELSE 0 END) AS terminalFlowKg
                FROM ts_point_value v
                INNER JOIN dev_point p ON p.id = v.point_id AND p.deleted = 0
                WHERE v.deleted = 0
                  AND v.ts >= #{startTime}
                  AND v.ts < #{endTime}
                  AND p.point_code IN ('HEAT.HP001.GJ', 'FLOW.G.001', 'FLOW.H.001',
                                       'FLOW.EB001.001', 'FLOW.TERM.001')
                GROUP BY DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR)
            ) t
            """)
    int insertHourly(@Param("startTime") LocalDateTime startTime,
                     @Param("endTime") LocalDateTime endTime);

    /**
     * 由小时行汇总日行；日累计值等于当日各小时之和。
     */
    @Insert("""
            INSERT INTO stat_run_data
                (granularity, stat_time, heat_supply_gj, g_area_flow_kg, h_area_flow_kg,
                 boiler_flow_kg, terminal_flow_kg, produced_steam_t, used_steam_t,
                 create_by, create_time, update_by, update_time, deleted)
            SELECT 'DAY',
                   DATE(t.stat_time),
                   SUM(t.heat_supply_gj),
                   SUM(t.g_area_flow_kg),
                   SUM(t.h_area_flow_kg),
                   SUM(t.boiler_flow_kg),
                   SUM(t.terminal_flow_kg),
                   ROUND(SUM(t.h_area_flow_kg) / 1000, 4),
                   ROUND(SUM(t.terminal_flow_kg) / 1000, 4),
                   0, NOW(), 0, NOW(), 0
            FROM stat_run_data t
            WHERE t.deleted = 0
              AND t.granularity = 'HOUR'
              AND t.stat_time >= #{startTime}
              AND t.stat_time < #{endTime}
            GROUP BY DATE(t.stat_time)
            """)
    int insertDaily(@Param("startTime") LocalDateTime startTime,
                    @Param("endTime") LocalDateTime endTime);

    /**
     * 由日行汇总月行；月累计值等于当月各日之和。
     */
    @Insert("""
            INSERT INTO stat_run_data
                (granularity, stat_time, heat_supply_gj, g_area_flow_kg, h_area_flow_kg,
                 boiler_flow_kg, terminal_flow_kg, produced_steam_t, used_steam_t,
                 create_by, create_time, update_by, update_time, deleted)
            SELECT 'MONTH',
                   STR_TO_DATE(CONCAT(DATE_FORMAT(t.stat_time, '%Y-%m'), '-01'), '%Y-%m-%d'),
                   SUM(t.heat_supply_gj),
                   SUM(t.g_area_flow_kg),
                   SUM(t.h_area_flow_kg),
                   SUM(t.boiler_flow_kg),
                   SUM(t.terminal_flow_kg),
                   ROUND(SUM(t.h_area_flow_kg) / 1000, 4),
                   ROUND(SUM(t.terminal_flow_kg) / 1000, 4),
                   0, NOW(), 0, NOW(), 0
            FROM stat_run_data t
            WHERE t.deleted = 0
              AND t.granularity = 'DAY'
              AND t.stat_time >= #{startTime}
              AND t.stat_time < #{endTime}
            GROUP BY DATE_FORMAT(t.stat_time, '%Y-%m')
            """)
    int insertMonthly(@Param("startTime") LocalDateTime startTime,
                      @Param("endTime") LocalDateTime endTime);

    @Select(PERIOD_SELECT)
    IPage<RunDataRow> pagePeriods(IPage<RunDataRow> page,
                                  @Param("granularity") String granularity,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);

    @Select(PERIOD_SELECT)
    List<RunDataRow> listPeriods(@Param("granularity") String granularity,
                                 @Param("startTime") LocalDateTime startTime,
                                 @Param("endTime") LocalDateTime endTime);

    /**
     * 按日期区间汇总生产汽量与使用汽量；取小时行，避免依赖当日尚未生成的日行。
     * 日期范围左闭右开。
     */
    @Select("""
            SELECT COALESCE(ROUND(SUM(h_area_flow_kg) / 1000, 4), 0) AS producedSteamT,
                   COALESCE(ROUND(SUM(terminal_flow_kg) / 1000, 4), 0) AS usedSteamT
            FROM stat_run_data
            WHERE deleted = 0
              AND granularity = 'HOUR'
              AND stat_time >= #{startTime}
              AND stat_time < #{endTime}
            """)
    RunSteamSumRow sumSteamByRange(@Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);
}
