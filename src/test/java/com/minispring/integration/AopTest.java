package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.aop.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

interface CalculatorService {
    int add(int a, int b);
    int subtract(int a, int b);
}

@Component
class CalculatorServiceImpl implements CalculatorService {
    public int add(int a, int b) { return a + b; }
    public int subtract(int a, int b) { return a - b; }
}

@Component
class Greeter {
    public String sayHello(String name) {
        return "Hello, " + name;
    }
}

@Aspect
@Component
class LoggingAspect {
    static boolean beforeCalled = false;
    static boolean afterCalled = false;
    static boolean afterReturningCalled = false;
    static boolean greeterBeforeCalled = false;

    @Before("execution(* com.minispring.integration.CalculatorServiceImpl.*(..))")
    public void logBefore() {
        beforeCalled = true;
    }

    @After("execution(* com.minispring.integration.CalculatorServiceImpl.*(..))")
    public void logAfter() {
        afterCalled = true;
    }

    @AfterReturning("execution(* com.minispring.integration.CalculatorServiceImpl.add(..))")
    public void logReturn() {
        afterReturningCalled = true;
    }

    @Before("execution(* com.minispring.integration.Greeter.*(..))")
    public void logGreeter() {
        greeterBeforeCalled = true;
    }
}

class AopTest {

    @Test
    void jdkProxyShouldApplyAdviceToInterfaceBasedBean() {
        LoggingAspect.beforeCalled = false;
        LoggingAspect.afterCalled = false;
        LoggingAspect.afterReturningCalled = false;

        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        CalculatorService calc = ctx.getBean(CalculatorService.class);

        assertTrue(java.lang.reflect.Proxy.isProxyClass(calc.getClass()));

        int result = calc.add(3, 5);
        assertEquals(8, result);

        assertTrue(LoggingAspect.beforeCalled);
        assertTrue(LoggingAspect.afterCalled);
        assertTrue(LoggingAspect.afterReturningCalled);

        ctx.close();
    }

    @Test
    void cglibProxyShouldApplyAdviceToNoInterfaceBean() {
        LoggingAspect.greeterBeforeCalled = false;

        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        Greeter greeter = ctx.getBean(Greeter.class);

        assertTrue(greeter.getClass().getName().contains("$$"));

        String result = greeter.sayHello("World");
        assertEquals("Hello, World", result);
        assertTrue(LoggingAspect.greeterBeforeCalled);

        ctx.close();
    }
}
