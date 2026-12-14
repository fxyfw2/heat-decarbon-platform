package com.lvbosen.thermal.module.carbon.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 能效碳排的补充取数：雷达图所需的类型电量与锅炉主机效率。
 *
 * <p>这两项不属于月度聚合表字段（能效表只存系统电量，不含热泵单机电量），
 * 也不宜由碳排模块复制健康评估或能耗聚合的算法，故以只读标量查询补齐。</p>
 */
@Mapper
public interface CarbonIndicatorMapper {

    /**
     * 指定日期区间内某一设备类型的电量合计；系统总表行（device_id = 0）不参与。
     */
    @Select("""
            SELECT COALESCE(SUM(d.total_energy), 0)
            FROM stat_energy_sharing_daily d
            INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
            INNER JOIN dev_device_type t ON t.id = dev.type_id AND t.deleted = 0
            WHERE d.deleted = 0
              AND d.device_id > 0
              AND d.stat_date >= #{startDate}
              AND d.stat_date <= #{endDate}
              AND t.type_code = #{typeCode}
            """)
    BigDecimal selectTypeEnergy(@Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate,
                                @Param("typeCode") String typeCode);

    /**
     * 锅炉主机最新一次健康评估的当前效率；同类型多台设备时按额定功率降序取主机。
     */
    @Select("""
            SELECT h.efficiency_current
            FROM ops_device_health h
            INNER JOIN dev_device d ON d.id = h.device_id AND d.deleted = 0
            INNER JOIN dev_device_type t ON t.id = d.type_id AND t.deleted = 0
            WHERE h.deleted = 0
              AND t.type_code = #{typeCode}
              AND h.efficiency_current IS NOT NULL
            ORDER BY d.rated_power DESC, h.assess_date DESC, h.id DESC
            LIMIT 1
            """)
    BigDecimal selectLatestTypeEfficiency(@Param("typeCode") String typeCode);
}
