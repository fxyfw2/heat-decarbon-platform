package com.lvbosen.thermal.module.monitor.dto;

import com.lvbosen.thermal.module.monitor.enums.AdjustMode;
import com.lvbosen.thermal.module.monitor.enums.RunMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 运行模式切换请求。
 * <p>运行模式与调节模式一并提交，避免两次请求之间出现“新模式 + 旧目标”的中间态；
 * 调用方切换其中一个时，另一个传当前值即可。</p>
 */
@Data
@Schema(description = "运行模式切换请求")
public class ModeSwitchRequest {

    @NotNull(message = "请选择运行模式")
    @Schema(description = "目标运行模式：AI / AUTO / MANUAL", example = "AI")
    private RunMode runMode;

    @NotNull(message = "请选择调节模式")
    @Schema(description = "目标调节模式：ECONOMY / CARBON", example = "ECONOMY")
    private AdjustMode adjustMode;
}
