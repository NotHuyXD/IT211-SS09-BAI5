package com.example.demo.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Aspect
@Component
public class SystemFailureMonitorAspect {

    private static final Logger log = LoggerFactory.getLogger(SystemFailureMonitorAspect.class);

    @AfterThrowing(
            pointcut = "execution(* com.example.demo.service.OrderService.*(..))",
            throwing = "ex"
    )
    public void logSystemFailureOnce(JoinPoint joinPoint, Throwable ex) {
        String requestId = UUID.randomUUID().toString();

        try {
            MDC.put("requestId", requestId);

            String className = joinPoint.getSignature()
                    .getDeclaringType()
                    .getSimpleName();

            String methodName = joinPoint.getSignature().getName();

            log.error(
                    "SYSTEM_FAILURE - requestId={}, class={}, method={}, errorMessage={}",
                    requestId,
                    className,
                    methodName,
                    ex.getMessage(),
                    ex
            );

        } finally {
            MDC.clear();
        }
    }
}