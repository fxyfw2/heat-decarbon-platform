package com.lvbosen.thermal.module.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 设备下拉选项：只暴露前端筛选需要的标识与名称。
 */
@Data
@Schema(description = "设备下拉选项")
public class DeviceOptionVO {

    @Schema(description = "设备 ID")
    private Long id;

    @Schema(description = "设备名称")
    private String name;
}
