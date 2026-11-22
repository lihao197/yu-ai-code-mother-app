package org.lcp.practice.yuaicodemother.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    /**
     * 自定义异常的错误码
     * 直接根据错误码区分什么类型的异常 是业务异常 或HTTP异常 或认证异常 等等
     */

    SUCCESS(0, "OK"),
    PARAMS_ERROR(40000, "params error"),
    NOT_LOGIN_ERROR(40100, "not login error"),
    NOT_AUTH_ERROR(40101, "no auth error"),
    NOT_FOUND_ERROR(40400, "not found error"),
    FORBIDDEN_ERROR(40300, "forbidden error"),
    SYSTEM_ERROR(50000, "system error"),
    OPERATION_ERROR(50001, "operation error");

    private int code; // 错误码用五位数，与HTTP内置错误码区分开
    private String message;

    ErrorCode(int code, String message){
        this.code = code;
        this.message = message;
    }
}
