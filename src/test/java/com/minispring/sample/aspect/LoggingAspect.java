package com.minispring.sample.aspect;

import com.minispring.aop.Aspect;
import com.minispring.aop.Before;
import com.minispring.aop.After;
import com.minispring.aop.AfterReturning;
import com.minispring.aop.AfterThrowing;
import com.minispring.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.minispring.sample.service..*(..))")
    public void beforeAdvice() {
        System.out.println("[AOP] >>> Before service method call");
    }

    @After("execution(* com.minispring.sample.service..*(..))")
    public void afterAdvice() {
        System.out.println("[AOP] <<< After service method call");
    }

    @AfterReturning("execution(* com.minispring.sample.service..*(..))")
    public void afterReturningAdvice() {
        System.out.println("[AOP] ✓  Method returned successfully");
    }

    @AfterThrowing("execution(* com.minispring.sample.service..*(..))")
    public void afterThrowingAdvice(Exception ex) {
        System.out.println("[AOP] ✗  Method threw: " + ex.getMessage());
    }
}
