package com.lvbosen.thermal.module.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.device.entity.DevDeviceType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 设备类型字典数据访问。
 */
@Mapper
public interface DevDeviceTypeMapper extends BaseMapper<DevDeviceType> {
}
