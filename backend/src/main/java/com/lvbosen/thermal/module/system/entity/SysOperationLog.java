package com.lvbosen.thermal.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 操作日志：记录敏感业务动作的操作人、来源与结果。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_operation_log")
public class SysOperationLog extends BaseEntity {

    private Long userId;

    private String username;

    /**
     * 业务模块，如「电价配置」。
     */
    private String module;

    /**
     * 业务动作，如「新增」「编辑」「删除」。
     */
    private String action;

    /**
     * HTTP 方法，如 POST。
     */
    private String method;

    /**
     * 请求路径。
     */
    private String requestUri;

    /**
     * 业务参数摘要。
     */
    private String requestParam;

    private String ip;

    /**
     * 操作结果：1 成功，0 失败。
     */
    private Integer status;

    private String errorMsg;

    private Long durationMs;

    private LocalDateTime operateTime;
}
