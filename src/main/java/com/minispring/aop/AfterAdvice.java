package com.minispring.aop;

import java.lang.reflect.Method;

public interface AfterAdvice {
    void after(Method method, Object[] args, Object target);
}
