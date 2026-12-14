package com.lvbosen.thermal.module.carbon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.carbon.entity.StatMonthlyEfficiency;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 月度能效统计数据访问。
 */
@Mapper
public interface StatMonthlyEfficiencyMapper extends BaseMapper<StatMonthlyEfficiency> {

    /**
     * 按月份区间（闭区间，yyyy-MM）查询，月份按升序返回。
     */
    @Select("""
            SELECT *
            FROM stat_monthly_efficiency
            WHERE deleted = 0
              AND stat_month >= #{startMonth}
              AND stat_month <= #{endMonth}
            ORDER BY stat_month
            """)
    List<StatMonthlyEfficiency> selectRange(@Param("startMonth") String startMonth,
                                            @Param("endMonth") String endMonth);
}
