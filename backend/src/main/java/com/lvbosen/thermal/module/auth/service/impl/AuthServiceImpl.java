package com.lvbosen.thermal.module.auth.service.impl;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.security.JwtTokenProvider;
import com.lvbosen.thermal.common.security.LoginUser;
import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.common.security.TokenBlacklist;
import com.lvbosen.thermal.module.auth.converter.AuthConverter;
import com.lvbosen.thermal.module.auth.dto.LoginRequest;
import com.lvbosen.thermal.module.auth.service.AuthService;
import com.lvbosen.thermal.module.auth.vo.LoginVO;
import com.lvbosen.thermal.module.auth.vo.UserInfoVO;
import com.lvbosen.thermal.module.system.entity.SysLoginLog;
import com.lvbosen.thermal.module.system.entity.SysUser;
import com.lvbosen.thermal.module.system.mapper.SysLoginLogMapper;
import com.lvbosen.thermal.module.system.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证服务实现：Spring Security 负责口令校验，JWT 负责会话凭证。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklist tokenBlacklist;
    private final AuthConverter authConverter;
    private final SysUserMapper sysUserMapper;
    private final SysLoginLogMapper sysLoginLogMapper;

    @Override
    public LoginVO login(LoginRequest request, String clientIp, String userAgent) {
        String username = request.getUsername().trim();
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.getPassword()));
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            String token = jwtTokenProvider.generateToken(loginUser);

            updateLoginInfo(loginUser.getUserId(), clientIp);
            recordLoginLog(loginUser.getUserId(), username, clientIp, userAgent, 1, "登录成功");
            log.info("用户登录成功：username={}, ip={}", username, clientIp);

            return LoginVO.builder()
                    .token(token)
                    .tokenType(TOKEN_TYPE)
                    .expiresIn(jwtTokenProvider.getExpireSeconds())
                    .userInfo(authConverter.toUserInfo(loginUser))
                    .build();
        } catch (DisabledException ex) {
            recordLoginLog(findUserId(username), username, clientIp, userAgent, 0, "账号已停用");
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        } catch (AuthenticationServiceException ex) {
            recordLoginLog(findUserId(username), username, clientIp, userAgent, 0, "认证服务异常");
            log.error("认证服务异常：username={}", username, ex);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        } catch (BadCredentialsException | UsernameNotFoundException ex) {
            recordLoginLog(findUserId(username), username, clientIp, userAgent, 0, "用户名或密码错误");
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        } catch (AuthenticationException ex) {
            recordLoginLog(findUserId(username), username, clientIp, userAgent, 0, "认证失败");
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        }
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        try {
            Claims claims = jwtTokenProvider.parseToken(token);
            tokenBlacklist.revoke(claims.getId(), claims.getExpiration().toInstant());
            log.info("用户退出登录：username={}", claims.getSubject());
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("登出时令牌已失效，忽略：{}", ex.getMessage());
        }
    }

    @Override
    public UserInfoVO currentUser() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return authConverter.toUserInfo(loginUser);
    }

    private void updateLoginInfo(Long userId, String clientIp) {
        try {
            SysUser update = new SysUser();
            update.setId(userId);
            update.setLastLoginTime(LocalDateTime.now());
            update.setLastLoginIp(truncate(clientIp, 64));
            sysUserMapper.updateById(update);
        } catch (Exception ex) {
            log.warn("更新用户登录信息失败：userId={}", userId, ex);
        }
    }

    private Long findUserId(String username) {
        SysUser user = sysUserMapper.selectByUsername(username);
        return user == null ? null : user.getId();
    }

    private void recordLoginLog(Long userId, String username, String clientIp,
                                String userAgent, int status, String message) {
        try {
            SysLoginLog loginLog = new SysLoginLog();
            loginLog.setUserId(userId);
            loginLog.setUsername(truncate(username, 50));
            loginLog.setIp(truncate(clientIp, 64));
            loginLog.setUserAgent(truncate(userAgent, 255));
            loginLog.setStatus(status);
            loginLog.setMessage(truncate(message, 255));
            loginLog.setLoginTime(LocalDateTime.now());
            sysLoginLogMapper.insert(loginLog);
        } catch (Exception ex) {
            log.error("登录日志写入失败：username={}", username, ex);
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
