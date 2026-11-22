package org.lcp.practice.yuaicodemother.common;

import org.lcp.practice.yuaicodemother.exception.ErrorCode;

/**
 * 快速构造响应结果类
 * 解决每次 new BaseResponse<?> 的问题，不优雅不美观
 */
public class ResultUtils {
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(data, ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage());
    }

    public static BaseResponse<?> error(ErrorCode errorCode) {
        return new BaseResponse<>(errorCode);
    }

    public static BaseResponse<?> error(int code, String message) {
        return new BaseResponse<>(code, message);
    }

    public static BaseResponse<?> error(ErrorCode errorCode, String message) {
        return new BaseResponse<>(null, errorCode.getCode(), message);
    }



}
