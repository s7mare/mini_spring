package com.minispring.aop;

import java.lang.reflect.Method;

public interface BeforeAdvice {
    void before(Method method, Object[] args, Object target);
}
