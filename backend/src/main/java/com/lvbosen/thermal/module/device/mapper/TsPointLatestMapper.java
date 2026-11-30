package com.lvbosen.thermal.module.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.device.entity.TsPointLatest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 测点最新值数据访问。
 */
@Mapper
public interface TsPointLatestMapper extends BaseMapper<TsPointLatest> {
}
