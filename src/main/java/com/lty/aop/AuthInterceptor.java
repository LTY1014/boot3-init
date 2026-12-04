package com.lty.aop;

import com.lty.annotation.AuthCheck;
import com.lty.common.ErrorCode;
import com.lty.exception.BusinessException;
import com.lty.model.entity.User;
import com.lty.service.UserService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限校验切面（支持方法级与类级 @AuthCheck，方法级优先）
 *
 * @author lty
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private UserService userService;

    @Around("@annotation(com.lty.annotation.AuthCheck) || @within(com.lty.annotation.AuthCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AuthCheck authCheck = method.getAnnotation(AuthCheck.class);
        if (authCheck == null) {
            authCheck = joinPoint.getTarget().getClass().getAnnotation(AuthCheck.class);
        }
        if (authCheck == null) {
            return joinPoint.proceed();
        }

        List<String> anyRole = Arrays.stream(authCheck.anyRole())
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .collect(Collectors.toList());
        String mustRole = StringUtils.trimToEmpty(authCheck.mustRole());

        // 当前登录用户
        User user = userService.getLoginUser();
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        String userRole = user.getUserRole();
        // 拥有任意权限即通过
        if (!CollectionUtils.isEmpty(anyRole)) {
            boolean matched = anyRole.stream().anyMatch(role -> role.equalsIgnoreCase(userRole));
            if (!matched) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
        }
        // 必须有指定权限才通过
        if (StringUtils.isNotBlank(mustRole)) {
            if (!mustRole.equalsIgnoreCase(userRole)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
        }
        // 通过权限校验，放行
        return joinPoint.proceed();
    }
}
