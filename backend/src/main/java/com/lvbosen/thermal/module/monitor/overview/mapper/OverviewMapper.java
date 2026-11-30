package com.lvbosen.thermal.module.monitor.overview.mapper;

import com.lvbosen.thermal.module.monitor.overview.dto.OverviewBenchmarkRow;
import com.lvbosen.thermal.module.monitor.overview.dto.OverviewHealthRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 运行总览指标取数。
 *
 * <p>电量、运行与电价三条公共查询已抽到 {@code AccountingMapper}，与结算试算共用；
 * 本 Mapper 只保留总览特有的行业基准与设备健康查询。</p>
 */
@Mapper
public interface OverviewMapper {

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
}
