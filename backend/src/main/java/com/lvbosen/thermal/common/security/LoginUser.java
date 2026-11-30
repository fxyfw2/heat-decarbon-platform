package com.lvbosen.thermal.common.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.List;

/**
 * 登录用户主体：携带用户资料、角色码、角色名称与权限码。
 * <p>本类不依赖任何业务实体，实体到主体的转换由认证模块完成。</p>
 */
@Getter
public class LoginUser implements UserDetails {

    private final Long userId;

    private final String username;

    private final String password;

    private final String realName;

    private final boolean enabled;

    private final List<String> roles;

    private final List<String> roleNames;

    private final List<String> permissions;

    private final List<GrantedAuthority> authorities;

    public LoginUser(Long userId, String username, String password, String realName, boolean enabled,
                     List<String> roles, List<String> roleNames, List<String> permissions) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.enabled = enabled;
        this.roles = List.copyOf(roles);
        this.roleNames = List.copyOf(roleNames);
        this.permissions = List.copyOf(permissions);
        this.authorities = buildAuthorities();
    }

    private List<GrantedAuthority> buildAuthorities() {
        List<GrantedAuthority> grantedAuthorities = new ArrayList<>(roles.size() + permissions.size());
        roles.forEach(role -> grantedAuthorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        permissions.forEach(permission -> grantedAuthorities.add(new SimpleGrantedAuthority(permission)));
        return List.copyOf(grantedAuthorities);
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
