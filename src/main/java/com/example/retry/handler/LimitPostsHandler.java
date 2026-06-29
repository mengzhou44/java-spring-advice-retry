package com.example.retry.handler;

import org.aspectj.lang.JoinPoint;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("limitPostsHandler")
public class LimitPostsHandler implements MethodInterceptHandler {

    @Override
    public Object handle(String[] attributes, JoinPoint jp, Object result) {
        int size = attributes.length > 0 ? Integer.parseInt(attributes[0]) : 2;
        if (!(result instanceof List<?> list) || list.size() <= size) {
            return result;
        }
        return list.subList(0, size);
    }
}
