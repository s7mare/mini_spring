package com.minispring.aop;

public class DefaultAopProxyFactory implements ProxyFactory {

    @Override
    public Object createProxy(Object target, PointcutAdvisor[] advisors) {
        Class<?> targetClass = target.getClass();
        if (targetClass.getInterfaces().length > 0) {
            return JdkDynamicAopProxy.createProxy(target, advisors);
        } else {
            return CglibAopProxy.createProxy(target, advisors);
        }
    }
}
