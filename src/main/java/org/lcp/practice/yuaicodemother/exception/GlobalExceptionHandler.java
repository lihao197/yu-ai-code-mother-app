package org.lcp.practice.yuaicodemother.exception;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.lcp.practice.yuaicodemother.common.BaseResponse;
import org.lcp.practice.yuaicodemother.common.ResultUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常捕获类，捕获在service层抛出的异常，并返回给前端
 * 需要借助spring web的注解 @RestControllerAdvice 来去捕获异常，在service层方法处加上 @ExceptionHandler 注解
 * 保证项目的健壮性，防止意料之外的异常
 */
@Hidden
@RestControllerAdvice
@Slf4j
/**
 * Knife4j是一款基于Swagger的增强工具，官网地址：https://doc.xiaominfo.com/
 * Spring Boot 版本 >= 3.4, OpenAPI3版本的knife4j，版本不兼容，则@RestControllerAdvice注解不兼容，无法正常使用，
 * 方法：给接口加上@Hidden注解即可，这样Swagger knife4j接口文档就不会扫描这个类，不被swagger加载
 */
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public BaseResponse<?> businessExceptionHandler(BusinessException e) {
        log.error("BusinessException:", e);
        return ResultUtils.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public BaseResponse<?> runtimeExceptionHandler(RuntimeException e){
        log.error("RuntimeException:", e);
        return ResultUtils.error(ErrorCode.SYSTEM_ERROR, "系统异常，请联系管理员");
    }
}
