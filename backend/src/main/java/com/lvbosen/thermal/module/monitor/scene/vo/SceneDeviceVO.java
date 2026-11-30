package com.lvbosen.thermal.module.monitor.scene.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 场景设备节点：前端按设备编码匹配固定布局，按运行状态着色。
 */
@Data
@Schema(description = "3D 组态设备")
public class SceneDeviceVO {

    @Schema(description = "设备 ID")
    private Long id;

    @Schema(description = "设备编码，与前端布局配置对应", example = "HP-001")
    private String code;

    @Schema(description = "设备名称", example = "高温热泵机组")
    private String name;

    @Schema(description = "设备类型编码", example = "HEAT_PUMP")
    private String typeCode;

    @Schema(description = "设备类型名称", example = "高温热泵")
    private String typeName;

    @Schema(description = "归属分区：G / H / COMMON")
    private String areaCode;

    @Schema(description = "安装位置")
    private String location;

    @Schema(description = "运行状态：RUNNING / STOPPED / MAINTENANCE")
    private String runStatus;

    @Schema(description = "设备测点最新值")
    private List<ScenePointVO> points;
}
