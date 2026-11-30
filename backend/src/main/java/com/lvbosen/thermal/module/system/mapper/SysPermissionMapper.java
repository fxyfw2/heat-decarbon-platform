package com.lvbosen.thermal.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.system.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限数据访问。
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    @Select("""
            SELECT DISTINCT p.*
            FROM sys_permission p
            INNER JOIN sys_role_permission rp ON rp.permission_id = p.id AND rp.deleted = 0
            INNER JOIN sys_user_role ur ON ur.role_id = rp.role_id AND ur.deleted = 0
            WHERE ur.user_id = #{userId} AND p.deleted = 0 AND p.status = 1
            ORDER BY p.sort_no ASC, p.id ASC
            """)
    List<SysPermission> selectByUserId(@Param("userId") Long userId);
}
