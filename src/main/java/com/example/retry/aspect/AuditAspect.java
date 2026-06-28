package com.example.retry.aspect;

import com.example.retry.context.RequestContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Aspect
@Component
public class AuditAspect {

    @AfterReturning(pointcut = "@annotation(com.example.retry.annotation.Audit)", returning = "result")
    public void afterReturning(JoinPoint jp, Object result) {
        String loginId = RequestContext.getLoginId();
        log.info("[AUDIT] method={} loginId={} timestamp={}",
                jp.getSignature().toShortString(),
                loginId != null ? loginId : "anonymous",
                Instant.now());
    }
}
