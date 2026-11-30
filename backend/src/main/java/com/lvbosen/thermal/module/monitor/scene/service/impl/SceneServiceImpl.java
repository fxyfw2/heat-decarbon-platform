package com.lvbosen.thermal.module.monitor.scene.service.impl;

import com.lvbosen.thermal.module.monitor.scene.dto.SceneDeviceRow;
import com.lvbosen.thermal.module.monitor.scene.dto.ScenePointRow;
import com.lvbosen.thermal.module.monitor.scene.mapper.SceneMapper;
import com.lvbosen.thermal.module.monitor.scene.service.SceneService;
import com.lvbosen.thermal.module.monitor.scene.vo.SceneDeviceVO;
import com.lvbosen.thermal.module.monitor.scene.vo.ScenePointVO;
import com.lvbosen.thermal.module.monitor.scene.vo.SceneVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 3D 组态快照实现：一次查询设备、一次查询测点，在内存中按设备聚合。
 *
 * <p>设备位置不在数据库中维护，前端按设备编码匹配固定布局；接口只负责
 * “有哪些设备、当前什么状态、最新测点值是多少”，增删设备无需改渲染逻辑。</p>
 */
@Service
@RequiredArgsConstructor
public class SceneServiceImpl implements SceneService {

    private final SceneMapper sceneMapper;

    @Override
    @Transactional(readOnly = true)
    public SceneVO getScene() {
        Map<Long, List<ScenePointVO>> pointsByDevice = groupPoints(sceneMapper.selectPoints());
        List<SceneDeviceVO> devices = new ArrayList<>();
        for (SceneDeviceRow row : sceneMapper.selectDevices()) {
            SceneDeviceVO device = new SceneDeviceVO();
            device.setId(row.getId());
            device.setCode(row.getDeviceCode());
            device.setName(row.getDeviceName());
            device.setTypeCode(row.getTypeCode());
            device.setTypeName(row.getTypeName());
            device.setAreaCode(row.getAreaCode());
            device.setLocation(row.getLocation());
            device.setRunStatus(row.getRunStatus());
            device.setPoints(pointsByDevice.getOrDefault(row.getId(), new ArrayList<>()));
            devices.add(device);
        }
        SceneVO scene = new SceneVO();
        scene.setGeneratedAt(LocalDateTime.now());
        scene.setDevices(devices);
        return scene;
    }

    /**
     * 按设备聚合测点，保持 Mapper 返回的排序；无测点设备在组装设备时补空列表。
     */
    private Map<Long, List<ScenePointVO>> groupPoints(List<ScenePointRow> rows) {
        Map<Long, List<ScenePointVO>> grouped = new HashMap<>();
        for (ScenePointRow row : rows) {
            ScenePointVO point = new ScenePointVO();
            point.setCode(row.getPointCode());
            point.setName(row.getPointName());
            point.setType(row.getPointType());
            point.setUnit(row.getUnit());
            point.setValue(row.getPointValue());
            point.setTs(row.getTs());
            point.setQuality(row.getQuality());
            grouped.computeIfAbsent(row.getDeviceId(), key -> new ArrayList<>()).add(point);
        }
        return grouped;
    }
}
