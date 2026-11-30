package com.lvbosen.thermal.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.system.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联数据访问。
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}
