package com.minispring.aop;

import com.minispring.beans.factory.BeanPostProcessor;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * BeanPostProcessor that scans @Aspect beans and creates AOP proxies
 * for beans whose methods match the aspect's pointcut expressions.
 */
public class AspectBeanPostProcessor implements BeanPostProcessor {

    private final List<PointcutAdvisor> advisors = new ArrayList<>();

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        if (bean.getClass().isAnnotationPresent(Aspect.class)) {
            parseAspectBean(bean);
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean.getClass().isAnnotationPresent(Aspect.class)) {
            return bean;
        }

        List<PointcutAdvisor> matchedAdvisors = new ArrayList<>();
        for (PointcutAdvisor advisor : advisors) {
            for (Method method : bean.getClass().getMethods()) {
                try {
                    if (advisor.getPointcut().matches(method, bean.getClass())) {
                        matchedAdvisors.add(advisor);
                        break;
                    }
                } catch (Exception ignored) {}
            }
        }

        if (matchedAdvisors.isEmpty()) {
            return bean;
        }

        ProxyFactory factory = new DefaultAopProxyFactory();
        return factory.createProxy(bean, matchedAdvisors.toArray(new PointcutAdvisor[0]));
    }

    private void parseAspectBean(Object aspectBean) {
        Class<?> aspectClass = aspectBean.getClass();
        for (Method method : aspectClass.getDeclaredMethods()) {
            String expression = null;
            Object adviceType = null;

            if (method.isAnnotationPresent(Before.class)) {
                expression = method.getAnnotation(Before.class).value();
                adviceType = createBeforeAdvice(aspectBean, method);
            } else if (method.isAnnotationPresent(After.class)) {
                expression = method.getAnnotation(After.class).value();
                adviceType = createAfterAdvice(aspectBean, method);
            } else if (method.isAnnotationPresent(AfterReturning.class)) {
                expression = method.getAnnotation(AfterReturning.class).value();
                adviceType = createAfterReturningAdvice(aspectBean, method);
            } else if (method.isAnnotationPresent(AfterThrowing.class)) {
                expression = method.getAnnotation(AfterThrowing.class).value();
                adviceType = createThrowsAdvice(aspectBean, method);
            }

            if (expression != null && adviceType != null) {
                Pointcut pointcut = new AspectJExpressionPointcut(expression);
                advisors.add(new PointcutAdvisor(pointcut, adviceType));
            }
        }
    }

    private BeforeAdvice createBeforeAdvice(Object aspectBean, Method method) {
        return (m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean);
            } catch (Exception e) {
                throw new RuntimeException("Error invoking @Before advice", e);
            }
        };
    }

    private AfterAdvice createAfterAdvice(Object aspectBean, Method method) {
        return (m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean);
            } catch (Exception e) {
                throw new RuntimeException("Error invoking @After advice", e);
            }
        };
    }

    private AfterReturningAdvice createAfterReturningAdvice(Object aspectBean, Method method) {
        return (returnValue, m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean);
            } catch (Exception e) {
                throw new RuntimeException("Error invoking @AfterReturning advice", e);
            }
        };
    }

    private ThrowsAdvice createThrowsAdvice(Object aspectBean, Method method) {
        return (ex, m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean, ex);
            } catch (Exception exc) {
                throw new RuntimeException("Error invoking @AfterThrowing advice", exc);
            }
        };
    }
}
