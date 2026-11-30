package com.lvbosen.thermal.module.monitor.scene.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场景测点值：标注与设备详情共用同一份最新值。
 */
@Data
@Schema(description = "3D 组态测点")
public class ScenePointVO {

    @Schema(description = "测点位号", example = "TEMP.HP001.SUPPLY")
    private String code;

    @Schema(description = "测点名称", example = "高温热泵供水温度")
    private String name;

    @Schema(description = "测点类型：TEMP / PRESSURE / FLOW / POWER / ENERGY / HEAT / LEVEL / STATUS")
    private String type;

    @Schema(description = "计量单位", example = "°C")
    private String unit;

    @Schema(description = "最新值；未采集时为 null")
    private BigDecimal value;

    @Schema(description = "采集时间；未采集时为 null")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime ts;

    @Schema(description = "数据质量：1 正常，0 异常；未采集时为 null")
    private Integer quality;
}
