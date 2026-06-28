package com.example.retry.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LogAspect {

    @Around("@annotation(com.example.retry.annotation.Log)")
    public Object logExecution(ProceedingJoinPoint pjp) throws Throwable {
        String sig = pjp.getSignature().toShortString();
        log.info("[ENTER] {}", sig);
        try {
            Object res = pjp.proceed();
            log.info("[EXIT] {} completed", sig);
            return res;
        } catch (Throwable t) {
            log.error("[ERROR] {} failed: {}", sig, t.toString());
            throw t;
        }
    }
}
