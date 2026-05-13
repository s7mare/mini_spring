package com.minispring.aop;

import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class CglibAopProxy implements MethodInterceptor {

    private final Object target;
    private final PointcutAdvisor[] advisors;

    public CglibAopProxy(Object target, PointcutAdvisor[] advisors) {
        this.target = target;
        this.advisors = advisors;
    }

    public static Object createProxy(Object target, PointcutAdvisor[] advisors) {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(target.getClass());
        enhancer.setCallback(new CglibAopProxy(target, advisors));
        return enhancer.create();
    }

    @Override
    public Object intercept(Object obj, Method method, Object[] args, MethodProxy proxy) throws Throwable {
        List<PointcutAdvisor> matching = findMatchingAdvisors(method);
        if (matching.isEmpty()) {
            return proxy.invoke(target, args);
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
