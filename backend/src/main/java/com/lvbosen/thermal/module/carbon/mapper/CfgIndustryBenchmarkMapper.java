package com.lvbosen.thermal.module.carbon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.carbon.entity.CfgIndustryBenchmark;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 行业能效基准数据访问。
 */
@Mapper
public interface CfgIndustryBenchmarkMapper extends BaseMapper<CfgIndustryBenchmark> {

    /**
     * 查询指定年份的全部基准指标。
     */
    @Select("""
            SELECT *
            FROM cfg_industry_benchmark
            WHERE deleted = 0
              AND benchmark_year = #{year}
            ORDER BY id
            """)
    List<CfgIndustryBenchmark> selectByYear(@Param("year") int year);
}
