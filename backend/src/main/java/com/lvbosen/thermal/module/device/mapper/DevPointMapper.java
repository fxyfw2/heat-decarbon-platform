package com.lvbosen.thermal.module.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.device.entity.DevPoint;
import org.apache.ibatis.annotations.Mapper;

/**
 * 测点定义数据访问。
 */
@Mapper
public interface DevPointMapper extends BaseMapper<DevPoint> {
}
