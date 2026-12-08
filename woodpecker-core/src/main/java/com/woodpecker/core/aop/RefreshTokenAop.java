package com.woodpecker.core.aop;

import com.woodpecker.core.entity.ResultMap;
import com.woodpecker.core.utils.TokenManager;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * Token 自动续期切面。
 * 拦截所有标注 @RefreshToken 的 Controller，方法正常返回后统一包装为 ResultMap 并刷新 token。
 */
@Aspect
@Slf4j
@Component
@Order(Integer.MAX_VALUE)
public class RefreshTokenAop {

    @Resource
    private TokenManager tokenManager;

    @Pointcut("@within(RefreshToken)")
    public void pointCut() {

    }

    @Around(value = "pointCut()")
    public Object doAroundReturningAdvice(ProceedingJoinPoint point) throws Throwable {
        Object[] args = point.getArgs();

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        Object result = point.proceed(args);

        return ResponseEntity.ok(new ResultMap(tokenManager).successAndRefreshToken(request).payload(result));
    }
}
