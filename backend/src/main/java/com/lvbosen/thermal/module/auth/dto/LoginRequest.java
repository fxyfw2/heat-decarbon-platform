package com.lvbosen.thermal.module.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求。
 */
@Data
@Schema(description = "登录请求")
public class LoginRequest {

    @NotBlank(message = "请输入用户名")
    @Size(max = 50, message = "用户名长度不能超过 50 个字符")
    @Schema(description = "用户名", example = "admin")
    private String username;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 32, message = "密码长度需在 6-32 个字符之间")
    @Schema(description = "密码", example = "123456")
    private String password;
}
