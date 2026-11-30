package com.lvbosen.thermal.common.api;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 统一响应体。
 *
 * @param <T> 业务数据类型
 */
@Getter
@Schema(description = "统一响应体")
public class Result<T> {

    @Schema(description = "业务状态码，0 表示成功", example = "0")
    private final int code;

    @Schema(description = "提示信息", example = "操作成功")
    private final String message;

    @Schema(description = "业务数据")
    private final T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> error(ErrorCode errorCode) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    public static <T> Result<T> error(ErrorCode errorCode, String message) {
        return new Result<>(errorCode.getCode(), message, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
