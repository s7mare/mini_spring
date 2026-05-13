package com.minispring.aop;

public class PointcutAdvisor {

    private final Pointcut pointcut;
    private final Object advice;

    public PointcutAdvisor(Pointcut pointcut, Object advice) {
        this.pointcut = pointcut;
        this.advice = advice;
    }

    public Pointcut getPointcut() {
        return pointcut;
    }

    public Object getAdvice() {
        return advice;
    }
}
