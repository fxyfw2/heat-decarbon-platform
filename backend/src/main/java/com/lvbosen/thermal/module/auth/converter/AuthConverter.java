package com.lvbosen.thermal.module.auth.converter;

import com.lvbosen.thermal.common.security.LoginUser;
import com.lvbosen.thermal.module.auth.vo.UserInfoVO;
import org.mapstruct.Mapper;

/**
 * 登录用户到对外用户信息的转换。
 */
@Mapper(componentModel = "spring")
public interface AuthConverter {

    UserInfoVO toUserInfo(LoginUser loginUser);
}
