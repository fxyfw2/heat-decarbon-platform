package com.lvbosen.thermal.module.monitor.scene.dto;

import lombok.Data;

/**
 * 3D 组态设备行：设备台账与类型名称，供场景节点着色与详情展示。
 */
@Data
public class SceneDeviceRow {

    private Long id;

    private String deviceCode;

    private String deviceName;

    private String typeCode;

    private String typeName;

    private String areaCode;

    private String location;

    /**
     * 运行状态：RUNNING / STOPPED / MAINTENANCE。
     */
    private String runStatus;
}
