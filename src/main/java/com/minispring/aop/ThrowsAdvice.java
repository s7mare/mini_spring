package com.minispring.aop;

import java.lang.reflect.Method;

public interface ThrowsAdvice {
    void afterThrowing(Exception ex, Method method, Object[] args, Object target);
}
