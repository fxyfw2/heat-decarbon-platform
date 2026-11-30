package com.lvbosen.thermal.common.exception;

import com.lvbosen.thermal.common.api.ErrorCode;
import lombok.Getter;

/**
 * 可预期的业务异常，携带统一错误码与 HTTP 状态。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
