package com.example.retry.aspect;

import com.example.retry.annotation.PostMethodIntercept;
import com.example.retry.annotation.PostMethodIntercepts;
import com.example.retry.handler.MethodInterceptHandler;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class PostMethodInterceptAspect {

    private final ApplicationContext applicationContext;
    @Around("@annotation(intercept)")
    public Object aroundSingle(ProceedingJoinPoint pjp, PostMethodIntercept intercept) throws Throwable {
        Object result = pjp.proceed();
        return applicationContext.getBean(intercept.handlerBean(), MethodInterceptHandler.class)
                .handle(intercept.value(), pjp, result);
    }

    @Around("@annotation(postMethodIntercepts)")
    public Object aroundMultiple(ProceedingJoinPoint pjp, PostMethodIntercepts postMethodIntercepts) throws Throwable {
        Object result = pjp.proceed();
        for (PostMethodIntercept intercept : postMethodIntercepts.value()) {
            result = applicationContext.getBean(intercept.handlerBean(), MethodInterceptHandler.class)
                    .handle(intercept.value(), pjp, result);
        }
        return result;
    }
}
