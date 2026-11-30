package com.lvbosen.thermal.module.dispatch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.dispatch.entity.BizForecastReview;
import org.apache.ibatis.annotations.Mapper;

/**
 * T+1 回看数据访问；按 {@code review_date} 查询与唯一键保证一天一条。
 */
@Mapper
public interface BizForecastReviewMapper extends BaseMapper<BizForecastReview> {
}
