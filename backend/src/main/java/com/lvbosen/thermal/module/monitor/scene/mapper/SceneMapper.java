package com.lvbosen.thermal.module.monitor.scene.mapper;

import com.lvbosen.thermal.module.monitor.scene.dto.SceneDeviceRow;
import com.lvbosen.thermal.module.monitor.scene.dto.ScenePointRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 3D 组态数据访问：设备台账与测点最新值。
 *
 * <p>组态只读取设备、测点与最新值三张表，不写库；测点定义左连接最新值，
 * 未采集的测点保留在设备详情中并以空值展示，避免页面因缺数据而丢失测点。</p>
 */
@Mapper
public interface SceneMapper {

    /**
     * 查询全部未删除设备，按设备类型排序号与设备 ID 稳定排序。
     */
    @Select("""
            SELECT d.id,
                   d.device_code,
                   d.device_name,
                   t.type_code,
                   t.type_name,
                   d.area_code,
                   d.location,
                   d.run_status
            FROM dev_device d
            LEFT JOIN dev_device_type t ON t.id = d.type_id AND t.deleted = 0
            WHERE d.deleted = 0
            ORDER BY t.sort_no, d.id
            """)
    List<SceneDeviceRow> selectDevices();

    /**
     * 查询启用测点的最新值；最新值缺失时 value / ts / quality 为空。
     */
    @Select("""
            SELECT p.device_id,
                   p.point_code,
                   p.point_name,
                   p.point_type,
                   p.unit,
                   l.point_value,
                   l.ts,
                   l.quality
            FROM dev_point p
            LEFT JOIN ts_point_latest l ON l.point_id = p.id AND l.deleted = 0
            WHERE p.deleted = 0
              AND p.status = 1
            ORDER BY p.device_id, p.sort_no, p.id
            """)
    List<ScenePointRow> selectPoints();
}
