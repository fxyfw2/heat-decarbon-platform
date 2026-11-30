package com.lvbosen.thermal.module.monitor.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 运行模式状态快照，经实时通道推送给前端。
 */
@Data
@Builder
@Schema(description = "运行模式状态")
public class ModeStateVO {

    @Schema(description = "运行模式编码", example = "AUTO")
    private String runMode;

    @Schema(description = "运行模式名称", example = "自动模式")
    private String runModeLabel;

    @Schema(description = "调节模式编码", example = "ECONOMY")
    private String adjustMode;

    @Schema(description = "调节模式名称", example = "经济模式")
    private String adjustModeLabel;
}
