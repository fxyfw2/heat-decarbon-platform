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
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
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

    private static final int ERROR_MESSAGE_MAX_LENGTH = 500;

    private final SysOperationLogMapper sysOperationLogMapper;

    @Override
    public void recordSuccess(String module, String action, String detail) {
        record(module, action, detail, 1, null);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void recordFailure(String module, String action, String detail, String errorMessage) {
        record(module, action, detail, 0, errorMessage);
    }

    private void record(String module, String action, String detail, int status, String errorMessage) {
        try {
            SysOperationLog operationLog = new SysOperationLog();
            operationLog.setUserId(SecurityUtils.getUserId());
            operationLog.setUsername(SecurityUtils.getUsername());
            operationLog.setModule(module);
            operationLog.setAction(action);
            operationLog.setRequestParam(detail);
            operationLog.setStatus(status);
            operationLog.setErrorMsg(truncate(errorMessage));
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

    private static String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() > ERROR_MESSAGE_MAX_LENGTH
                ? value.substring(0, ERROR_MESSAGE_MAX_LENGTH)
                : value;
    }
}
