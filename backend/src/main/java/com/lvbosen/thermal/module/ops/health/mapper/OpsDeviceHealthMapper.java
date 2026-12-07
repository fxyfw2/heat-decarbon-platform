package com.lvbosen.thermal.module.ops.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.ops.health.entity.OpsDeviceHealth;
import com.lvbosen.thermal.module.ops.health.support.HealthDeviceRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备健康评估数据访问。
 */
@Mapper
public interface OpsDeviceHealthMapper extends BaseMapper<OpsDeviceHealth> {

    /**
     * 每台设备最新一次评估，联合设备台账与类型字典；只返回四个健康页类型。
     * 关联子查询取最新日期，避免把每日评估历史全部读入内存。
     */
    @Select("""
            SELECT h.id                AS id,
                   h.device_id         AS deviceId,
                   h.assess_date       AS assessDate,
                   h.health_score      AS healthScore,
                   h.efficiency_current AS efficiencyCurrent,
                   h.efficiency_rated  AS efficiencyRated,
                   h.running_hours     AS runningHours,
                   h.start_stop_count  AS startStopCount,
                   h.vibration         AS vibration,
                   h.current_value     AS currentValue,
                   h.remaining_life_years AS remainingLifeYears,
                   h.suggestion        AS suggestion,
                   h.low_score_warning AS lowScoreWarning,
                   h.assess_detail     AS assessDetail,
                   d.device_code       AS deviceCode,
                   d.device_name       AS deviceName,
                   d.model             AS model,
                   d.install_date      AS installDate,
                   d.commission_date   AS commissionDate,
                   d.design_life_years AS designLifeYears,
                   d.run_status        AS runStatus,
                   d.location          AS location,
                   t.id                AS typeId,
                   t.type_code         AS typeCode,
                   t.type_name         AS typeName
            FROM ops_device_health h
            INNER JOIN dev_device d ON d.id = h.device_id AND d.deleted = 0
            INNER JOIN dev_device_type t ON t.id = d.type_id AND t.deleted = 0
            WHERE h.deleted = 0
              AND t.type_code IN ('HEAT_PUMP', 'BOILER', 'CIRCULATOR', 'WASTE_HEAT')
              AND h.assess_date = (
                  SELECT MAX(h2.assess_date)
                  FROM ops_device_health h2
                  WHERE h2.device_id = h.device_id
                    AND h2.deleted = 0
              )
              AND (#{typeCode, jdbcType=VARCHAR} IS NULL OR t.type_code = #{typeCode, jdbcType=VARCHAR})
            ORDER BY h.health_score ASC, d.id ASC
            """)
    List<HealthDeviceRow> selectLatestRows(@Param("typeCode") String typeCode);

    /**
     * 指定设备最新一次评估，供详情与转工单使用。
     */
    @Select("""
            SELECT h.id                AS id,
                   h.device_id         AS deviceId,
                   h.assess_date       AS assessDate,
                   h.health_score      AS healthScore,
                   h.efficiency_current AS efficiencyCurrent,
                   h.efficiency_rated  AS efficiencyRated,
                   h.running_hours     AS runningHours,
                   h.start_stop_count  AS startStopCount,
                   h.vibration         AS vibration,
                   h.current_value     AS currentValue,
                   h.remaining_life_years AS remainingLifeYears,
                   h.suggestion        AS suggestion,
                   h.low_score_warning AS lowScoreWarning,
                   h.assess_detail     AS assessDetail,
                   d.device_code       AS deviceCode,
                   d.device_name       AS deviceName,
                   d.model             AS model,
                   d.install_date      AS installDate,
                   d.commission_date   AS commissionDate,
                   d.design_life_years AS designLifeYears,
                   d.run_status        AS runStatus,
                   d.location          AS location,
                   t.id                AS typeId,
                   t.type_code         AS typeCode,
                   t.type_name         AS typeName
            FROM ops_device_health h
            INNER JOIN dev_device d ON d.id = h.device_id AND d.deleted = 0
            INNER JOIN dev_device_type t ON t.id = d.type_id AND t.deleted = 0
            WHERE h.deleted = 0
              AND h.device_id = #{deviceId}
            ORDER BY h.assess_date DESC, h.id DESC
            LIMIT 1
            """)
    HealthDeviceRow selectLatestByDevice(@Param("deviceId") Long deviceId);
}
