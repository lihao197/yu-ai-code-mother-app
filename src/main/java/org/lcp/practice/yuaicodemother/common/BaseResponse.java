package org.lcp.practice.yuaicodemother.common;

import lombok.Data;
import org.lcp.practice.yuaicodemother.exception.ErrorCode;

import java.io.Serializable;

/**
 * 通用响应类
 * @param <T>
 */
@Data
public class BaseResponse<T> implements Serializable {
    /**
     * 对后端接口的返回进行封装。以便于和前端交互。
     * {
     *     data:"实际返回数据"
     *     code:40100,
     *     message:"OK"
     * }
     */
    private T data;
    private int code;
    private String message;

    public BaseResponse(T data, int code, String message) {
        this.data = data;
        this.code = code;
        this.message = message;
    }

    public BaseResponse(int code, T data) {
        this(data, code, "");
    }

    public BaseResponse(ErrorCode errorCode) {
        this(null, errorCode.getCode(), errorCode.getMessage());
    }

}
