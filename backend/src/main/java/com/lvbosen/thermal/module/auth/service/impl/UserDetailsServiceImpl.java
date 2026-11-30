package com.lvbosen.thermal.module.auth.service.impl;

import com.lvbosen.thermal.common.security.LoginUser;
import com.lvbosen.thermal.module.system.entity.SysPermission;
import com.lvbosen.thermal.module.system.entity.SysRole;
import com.lvbosen.thermal.module.system.entity.SysUser;
import com.lvbosen.thermal.module.system.mapper.SysPermissionMapper;
import com.lvbosen.thermal.module.system.mapper.SysRoleMapper;
import com.lvbosen.thermal.module.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 从数据库加载用户、角色与权限，供 Spring Security 认证使用。
 * <p>位于认证模块内，避免公共安全包反向依赖业务实体。</p>
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在：" + username);
        }

        List<SysRole> roles = sysRoleMapper.selectByUserId(user.getId());
        List<SysPermission> permissions = sysPermissionMapper.selectByUserId(user.getId());
        List<String> roleCodes = roles.stream().map(SysRole::getRoleCode).toList();
        List<String> roleNames = roles.stream().map(SysRole::getRoleName).toList();
        List<String> permissionCodes = permissions.stream()
                .map(SysPermission::getPermissionCode)
                .distinct()
                .toList();

        return new LoginUser(user.getId(), user.getUsername(), user.getPassword(), user.getRealName(),
                Integer.valueOf(1).equals(user.getStatus()), roleCodes, roleNames, permissionCodes);
    }
}
