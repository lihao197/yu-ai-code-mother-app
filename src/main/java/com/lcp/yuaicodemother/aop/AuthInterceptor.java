package com.lcp.yuaicodemother.aop;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import com.lcp.yuaicodemother.annotation.AuthCheck;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.model.entity.User;
import com.lcp.yuaicodemother.model.enums.UserRoleEnum;
import com.lcp.yuaicodemother.service.UserService;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuthInterceptor {

    @Resource
    public UserService userService;

    /**
     * @Around 定义拦截范围：只有加了@AuthCheck注解的方法才会被拦截
     * 方法校验是否拥有对应的权限
     * @param joinPoint
     * @param authCheck
     * @return
     */
    @Around("@annotation(authCheck)")
    public Object doIntercept(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        // 获取所需要的用户权限
        String mustRole = authCheck.mustRole();
        UserRoleEnum roleEnum = UserRoleEnum.getEnumByValue(mustRole);
        if(roleEnum == null){
            return joinPoint.proceed();
        }
        // 获取当前用户权限
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        User loginUser = userService.getLoginUser(request);

        UserRoleEnum userRoleEnum = UserRoleEnum.getEnumByValue(loginUser.getUserRole());
        // 拦截或放行
        ThrowUtils.throwIf(userRoleEnum==null, ErrorCode.NOT_AUTH_ERROR, "权限不足");
        ThrowUtils.throwIf(UserRoleEnum.ADMIN.equals(roleEnum) && !UserRoleEnum.ADMIN.equals(userRoleEnum), ErrorCode.NOT_AUTH_ERROR, "权限不足");

        return joinPoint.proceed();

    }
}
