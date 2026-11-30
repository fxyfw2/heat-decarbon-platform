package com.lvbosen.thermal.module.monitor.scene.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 3D 组态快照：设备、运行状态与最新测点值。
 *
 * <p>快照不落库，接口首次加载与实时通道推送共用同一份结构，前端据此更新
 * 设备着色与测点标注；场景坐标属于展示配置，不在响应中下发。</p>
 */
@Data
@Schema(description = "3D 组态快照")
public class SceneVO {

    @Schema(description = "快照生成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;

    @Schema(description = "设备节点列表")
    private List<SceneDeviceVO> devices;
}
