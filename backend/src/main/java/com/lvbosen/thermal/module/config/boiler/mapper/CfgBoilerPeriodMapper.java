package com.lvbosen.thermal.module.config.boiler.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.config.boiler.entity.CfgBoilerPeriod;
import org.apache.ibatis.annotations.Mapper;

/**
 * 电锅炉运行时段数据访问。
 */
@Mapper
public interface CfgBoilerPeriodMapper extends BaseMapper<CfgBoilerPeriod> {
}
