package com.lvbosen.thermal.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统角色。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    /**
     * 角色编码：ADMIN / DUTY_LEADER / OPS_ENGINEER / GUEST。
     */
    private String roleCode;

    private String roleName;

    private String description;

    private Integer sortNo;

    /**
     * 角色状态：1 启用，0 停用。
     */
    private Integer status;
}
