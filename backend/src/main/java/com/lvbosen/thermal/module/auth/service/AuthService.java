package com.lvbosen.thermal.module.auth.service;

import com.lvbosen.thermal.module.auth.dto.LoginRequest;
import com.lvbosen.thermal.module.auth.vo.LoginVO;
import com.lvbosen.thermal.module.auth.vo.UserInfoVO;

/**
 * 认证服务。
 */
public interface AuthService {

    /**
     * 校验账号密码并签发访问令牌。
     *
     * @param request   登录请求
     * @param clientIp  客户端 IP
     * @param userAgent 客户端标识
     */
    LoginVO login(LoginRequest request, String clientIp, String userAgent);

    /**
     * 注销当前令牌，使其在有效期内不可再次使用。
     */
    void logout(String token);

    /**
     * 获取当前登录用户信息与权限码。
     */
    UserInfoVO currentUser();
}
