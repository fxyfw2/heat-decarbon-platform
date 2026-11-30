package com.lvbosen.thermal.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.system.entity.SysParam;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通用参数数据访问。
 */
@Mapper
public interface SysParamMapper extends BaseMapper<SysParam> {
}
