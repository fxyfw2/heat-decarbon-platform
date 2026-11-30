package com.lvbosen.thermal.module.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 登录用户信息与权限码。
 */
@Data
@Schema(description = "登录用户信息")
public class UserInfoVO {

    @Schema(description = "用户 ID", example = "1")
    private Long userId;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "姓名", example = "系统管理员")
    private String realName;

    @Schema(description = "角色编码")
    private List<String> roles;

    @Schema(description = "角色名称")
    private List<String> roleNames;

    @Schema(description = "权限码")
    private List<String> permissions;
}
