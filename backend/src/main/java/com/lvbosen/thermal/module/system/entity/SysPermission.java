package com.lvbosen.thermal.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限点：菜单、按钮与接口级权限的统一载体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
public class SysPermission extends BaseEntity {

    private Long parentId;

    /**
     * 权限码，如 monitor:view、strategy:issue。
     */
    private String permissionCode;

    private String permissionName;

    /**
     * 权限类型：MENU / BUTTON / API。
     */
    private String permissionType;

    private String routePath;

    private String component;

    private String icon;

    private Integer sortNo;

    /**
     * 权限状态：1 启用，0 停用。
     */
    private Integer status;
}
