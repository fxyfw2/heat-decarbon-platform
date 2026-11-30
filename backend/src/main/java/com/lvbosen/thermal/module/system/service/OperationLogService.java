package com.lvbosen.thermal.module.system.service;

/**
 * 操作日志写入服务，供各业务模块在敏感操作完成后留痕。
 */
public interface OperationLogService {

    /**
     * 记录一次成功的业务操作。
     *
     * @param module 业务模块名称
     * @param action 业务动作
     * @param detail 业务参数摘要
     */
    void recordSuccess(String module, String action, String detail);

    /**
     * 记录一次失败的敏感业务操作，例如结算单邮件投递失败。
     *
     * @param module       业务模块名称
     * @param action       业务动作
     * @param detail       业务参数摘要
     * @param errorMessage 失败原因
     */
    void recordFailure(String module, String action, String detail, String errorMessage);
}
