package com.lvbosen.thermal.module.monitor.scene.service;

import com.lvbosen.thermal.module.monitor.scene.vo.SceneVO;

/**
 * 3D 组态快照服务。
 */
public interface SceneService {

    /**
     * 读取设备运行状态与测点最新值，组装场景快照。
     */
    SceneVO getScene();
}
