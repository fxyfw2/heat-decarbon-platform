package com.lvbosen.thermal.module.analysis.energy.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 能耗数据宽表列：一个计量电表设备占一列，末列为系统总表。
 */
@Data
@AllArgsConstructor
@Schema(description = "能耗数据宽表列")
public class EnergyDeviceColumnVO {

    @Schema(description = "设备 ID；系统总表为 0")
    private Long deviceId;

    @Schema(description = "列名，取设备名称；系统总表列为“系统总表”")
    private String deviceName;
}
