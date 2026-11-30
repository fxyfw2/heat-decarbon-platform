package com.lvbosen.thermal.module.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备台账数据访问。
 */
@Mapper
public interface DevDeviceMapper extends BaseMapper<DevDevice> {

    /**
     * 查询配置了电量测点的设备，供分时能耗与能耗数据的设备下拉使用。
     */
    @Select("""
            SELECT d.id AS id, d.device_name AS name
            FROM dev_device d
            WHERE d.deleted = 0
              AND EXISTS (
                  SELECT 1
                  FROM dev_point p
                  WHERE p.device_id = d.id
                    AND p.point_type = 'ENERGY'
                    AND p.deleted = 0
              )
            ORDER BY d.id
            """)
    List<DeviceOptionVO> selectEnergyDeviceOptions();
}
