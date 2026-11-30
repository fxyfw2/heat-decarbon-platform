package com.lvbosen.thermal.module.dispatch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 策略下发请求：可选携带幂等请求号。
 *
 * <p>{@code requestId} 由前端每次确认下发生成；一键下发时服务端按
 * {@code requestId + "-" + strategyId} 派生每条记录的请求号，重复提交同一请求号不会新增记录。</p>
 */
@Data
@Schema(description = "策略下发请求")
public class StrategyIssueRequest {

    @Size(max = 64, message = "幂等请求号长度不能超过 64")
    @Schema(description = "幂等请求号，缺省由服务端生成", example = "2f1c9a1e-8a52-4d4e-9a8c-0d0b3f6d1c77")
    private String requestId;
}
