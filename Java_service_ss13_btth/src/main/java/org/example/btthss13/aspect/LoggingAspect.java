package org.example.btthss13.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * AOP Logging Aspect – tự động log request và kết quả mà không cần sửa code nghiệp vụ.
 *
 * 3 Advice được triển khai:
 *  1. @Before       – log tên method controller trước khi thực thi
 *  2. @AfterReturning – log kết quả trả về từ service
 *  3. @Around       – đo và log thời gian thực thi của controller
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * Advice 1: @Before
     * Pointcut: tất cả method trong package controller.
     * Hành vi: Log tên method đang được gọi trước khi thực thi.
     */
    @Before("execution(* org.example.btthss13.controller.*.*(..))")
    public void logBeforeControllerMethod(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        logger.info("[AOP @Before] Calling {}.{}()", className, methodName);
    }

    /**
     * Advice 2: @AfterReturning
     * Pointcut: tất cả method trong package service.
     * Hành vi: Log kết quả trả về (result.toString()) sau khi service thực thi thành công.
     */
    @AfterReturning(
            pointcut = "execution(* org.example.btthss13.service.*.*(..))",
            returning = "result"
    )
    public void logAfterReturningServiceMethod(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String resultStr  = (result != null) ? result.toString() : "void";
        logger.info("[AOP @AfterReturning] {}.{}() returned: {}",
                joinPoint.getTarget().getClass().getSimpleName(), methodName, resultStr);
    }

    /**
     * Advice 3: @Around
     * Pointcut: tất cả method trong package controller.
     * Hành vi: Đo và log thời gian thực thi (milliseconds).
     */
    @Around("execution(* org.example.btthss13.controller.*.*(..))")
    public Object logAroundControllerMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className  = joinPoint.getTarget().getClass().getSimpleName();

        long startTime = System.currentTimeMillis();
        logger.info("[AOP @Around] START {}.{}()", className, methodName);

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            logger.error("[AOP @Around] {}.{}() threw exception after {} ms: {}",
                    className, methodName, elapsed, ex.getMessage());
            throw ex;
        }

        long elapsed = System.currentTimeMillis() - startTime;
        logger.info("[AOP @Around] END {}.{}() – executed in {} ms", className, methodName, elapsed);
        return result;
    }
}
