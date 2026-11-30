package com.lvbosen.thermal.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 登录日志。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_login_log")
public class SysLoginLog extends BaseEntity {

    private Long userId;

    private String username;

    private String ip;

    private String userAgent;

    /**
     * 登录结果：1 成功，0 失败。
     */
    private Integer status;

    private String message;

    private LocalDateTime loginTime;
}
