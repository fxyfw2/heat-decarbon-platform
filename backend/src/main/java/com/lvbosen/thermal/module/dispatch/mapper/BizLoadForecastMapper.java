package com.lvbosen.thermal.module.dispatch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.dispatch.entity.BizLoadForecast;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 负荷预测数据访问。
 *
 * <p>唯一键不含逻辑删除字段，重新生成同一天的预测时必须物理删除旧行，
 * 否则再次插入会与 {@code (forecast_date, forecast_time, source)} 冲突。</p>
 */
@Mapper
public interface BizLoadForecastMapper extends BaseMapper<BizLoadForecast> {

    /**
     * 物理删除指定日期与来源的全部预测行，供整份替换使用。
     */
    @Delete("""
            DELETE FROM biz_load_forecast
            WHERE forecast_date = #{forecastDate}
              AND source = #{source}
            """)
    int physicalDeleteByDateAndSource(@Param("forecastDate") LocalDate forecastDate,
                                      @Param("source") String source);

    /**
     * 查询指定日期与来源的预测行，按预测时点升序。
     */
    @Select("""
            SELECT id,
                   forecast_date,
                   forecast_time,
                   load_mw,
                   temperature,
                   source,
                   model_version,
                   create_by,
                   create_time,
                   update_by,
                   update_time
            FROM biz_load_forecast
            WHERE deleted = 0
              AND forecast_date = #{forecastDate}
              AND source = #{source}
            ORDER BY forecast_time
            """)
    List<BizLoadForecast> selectByDateAndSource(@Param("forecastDate") LocalDate forecastDate,
                                                @Param("source") String source);
}
