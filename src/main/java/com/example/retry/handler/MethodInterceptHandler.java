package com.example.retry.handler;

import org.aspectj.lang.JoinPoint;

public interface MethodInterceptHandler {

    Object handle(String[] attributes, JoinPoint jp, Object result);
}
