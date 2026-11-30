package com.lvbosen.thermal.module.system.service.impl;

import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.common.util.IpUtils;
import com.lvbosen.thermal.module.system.entity.SysOperationLog;
import com.lvbosen.thermal.module.system.mapper.SysOperationLogMapper;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 操作日志写入实现。
 * <p>日志写入失败只记录错误日志，不阻断业务操作。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final SysOperationLogMapper sysOperationLogMapper;

    @Override
    public void recordSuccess(String module, String action, String detail) {
        try {
            SysOperationLog operationLog = new SysOperationLog();
            operationLog.setUserId(SecurityUtils.getUserId());
            operationLog.setUsername(SecurityUtils.getUsername());
            operationLog.setModule(module);
            operationLog.setAction(action);
            operationLog.setRequestParam(detail);
            operationLog.setStatus(1);
            operationLog.setDurationMs(0L);
            operationLog.setOperateTime(LocalDateTime.now());
            fillRequestInfo(operationLog);
            sysOperationLogMapper.insert(operationLog);
        } catch (Exception ex) {
            log.error("操作日志写入失败：module={}, action={}", module, action, ex);
        }
    }

    private void fillRequestInfo(SysOperationLog operationLog) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            HttpServletRequest request = servletAttributes.getRequest();
            operationLog.setMethod(request.getMethod());
            operationLog.setRequestUri(request.getRequestURI());
            operationLog.setIp(IpUtils.getClientIp(request));
        }
    }
}
