package com.lvbosen.thermal.module.subscription.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订阅启停开关请求。
 */
@Data
@Schema(description = "订阅启停请求")
public class SubscriptionToggleRequest {

    @NotNull(message = "请提交启用状态")
    @Schema(description = "是否启用", example = "false")
    private Boolean enabled;
}
