package org.lcp.practice.yuaicodemother.exception;

import lombok.Getter;

/**
 * 一些异常是框架，系统内置依赖抛出的异常
 * 自定义异常的好处：
 *
 * 不符合业务逻辑时，抛出异常。与框架的异常来区分。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }
}
