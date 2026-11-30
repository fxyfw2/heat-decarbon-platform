package com.lvbosen.thermal.common.api;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 统一错误码。
 * <p>4xxxx 为业务与权限类错误，5xxxx 为系统类错误；0 表示成功。</p>
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "操作成功", HttpStatus.OK),

    BUSINESS_ERROR(40000, "业务处理失败", HttpStatus.BAD_REQUEST),
    PARAM_INVALID(40001, "请求参数不合法", HttpStatus.BAD_REQUEST),

    UNAUTHORIZED(40101, "未登录或登录状态已失效", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(40102, "登录凭证无效，请重新登录", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(40103, "登录凭证已过期，请重新登录", HttpStatus.UNAUTHORIZED),
    BAD_CREDENTIALS(40104, "用户名或密码错误", HttpStatus.UNAUTHORIZED),
    ACCOUNT_DISABLED(40105, "账号已停用，请联系管理员", HttpStatus.UNAUTHORIZED),

    FORBIDDEN(40301, "没有访问该资源的权限", HttpStatus.FORBIDDEN),
    NOT_FOUND(40400, "请求的资源不存在", HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED(40500, "请求方法不支持", HttpStatus.METHOD_NOT_ALLOWED),

    SYSTEM_ERROR(50000, "系统繁忙，请稍后重试", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
