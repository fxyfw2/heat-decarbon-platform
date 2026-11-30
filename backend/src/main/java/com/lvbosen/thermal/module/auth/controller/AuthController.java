package com.lvbosen.thermal.module.auth.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.common.security.TokenUtils;
import com.lvbosen.thermal.common.util.IpUtils;
import com.lvbosen.thermal.module.auth.dto.LoginRequest;
import com.lvbosen.thermal.module.auth.service.AuthService;
import com.lvbosen.thermal.module.auth.vo.LoginVO;
import com.lvbosen.thermal.module.auth.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证授权接口，路径与《软件设计文档》§6 保持一致。
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "认证授权", description = "登录、登出与当前用户信息")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "登录", description = "校验账号密码并返回访问令牌与权限码")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return Result.ok(authService.login(request,
                IpUtils.getClientIp(httpRequest),
                IpUtils.getUserAgent(httpRequest)));
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录", description = "将当前令牌加入黑名单，使其在有效期内不可再次使用")
    public Result<Void> logout(HttpServletRequest httpRequest) {
        authService.logout(TokenUtils.resolveBearerToken(httpRequest));
        return Result.ok();
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息", description = "返回用户名、姓名、角色与权限码")
    public Result<UserInfoVO> info() {
        return Result.ok(authService.currentUser());
    }
}
