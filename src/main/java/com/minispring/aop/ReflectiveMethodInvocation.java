package com.minispring.aop;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Implements a chain of responsibility for advice execution.
 */
public class ReflectiveMethodInvocation {

    private final Object target;
    private final Method method;
    private final Object[] arguments;
    private final List<PointcutAdvisor> advisors;
    private int currentIndex = -1;

    public ReflectiveMethodInvocation(Object target, Method method, Object[] arguments,
                                       List<PointcutAdvisor> advisors) {
        this.target = target;
        this.method = method;
        this.arguments = arguments;
        this.advisors = advisors;
    }

    public Object proceed() throws Throwable {
        currentIndex++;

        if (currentIndex < advisors.size()) {
            PointcutAdvisor advisor = advisors.get(currentIndex);
            Object advice = advisor.getAdvice();

            if (advice instanceof BeforeAdvice) {
                ((BeforeAdvice) advice).before(method, arguments, target);
                return proceed();
            } else {
                return proceed();
            }
        }

        try {
            method.setAccessible(true);
            Object result = method.invoke(target, arguments);

            for (PointcutAdvisor advisor : advisors) {
                if (advisor.getAdvice() instanceof AfterReturningAdvice) {
                    ((AfterReturningAdvice) advisor.getAdvice())
                        .afterReturning(result, method, arguments, target);
                }
            }
            return result;
        } catch (Exception e) {
            for (PointcutAdvisor advisor : advisors) {
                if (advisor.getAdvice() instanceof ThrowsAdvice) {
                    ((ThrowsAdvice) advisor.getAdvice())
                        .afterThrowing(e, method, arguments, target);
                }
            }
            throw e;
        } finally {
            for (PointcutAdvisor advisor : advisors) {
                if (advisor.getAdvice() instanceof AfterAdvice) {
                    ((AfterAdvice) advisor.getAdvice()).after(method, arguments, target);
                }
            }
        }
    }
}
