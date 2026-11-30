package com.lvbosen.thermal.module.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.device.entity.TsPointValue;
import org.apache.ibatis.annotations.Mapper;

/**
 * 测点历史值数据访问。
 */
@Mapper
public interface TsPointValueMapper extends BaseMapper<TsPointValue> {
}
