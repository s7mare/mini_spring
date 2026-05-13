package com.minispring.aop;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

public class JdkDynamicAopProxy implements InvocationHandler {

    private final Object target;
    private final PointcutAdvisor[] advisors;

    public JdkDynamicAopProxy(Object target, PointcutAdvisor[] advisors) {
        this.target = target;
        this.advisors = advisors;
    }

    public static Object createProxy(Object target, PointcutAdvisor[] advisors) {
        return Proxy.newProxyInstance(
            target.getClass().getClassLoader(),
            target.getClass().getInterfaces(),
            new JdkDynamicAopProxy(target, advisors)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        List<PointcutAdvisor> matching = findMatchingAdvisors(method);
        if (matching.isEmpty()) {
            method.setAccessible(true);
            return method.invoke(target, args);
        }
        return new ReflectiveMethodInvocation(target, method, args != null ? args : new Object[0], matching).proceed();
    }

    private List<PointcutAdvisor> findMatchingAdvisors(Method method) {
        List<PointcutAdvisor> result = new ArrayList<>();
        for (PointcutAdvisor advisor : advisors) {
            if (advisor.getPointcut().matches(method, target.getClass())) {
                result.add(advisor);
            }
        }
        return result;
    }
}
