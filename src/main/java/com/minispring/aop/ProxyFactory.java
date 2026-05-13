package com.minispring.aop;

public interface ProxyFactory {
    Object createProxy(Object target, PointcutAdvisor[] advisors);
}
