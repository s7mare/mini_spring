package com.minispring.context;

import com.minispring.beans.BeanDefinition;
import com.minispring.beans.BeansException;
import com.minispring.beans.factory.BeanPostProcessor;
import com.minispring.core.AbstractAutowireCapableBeanFactory;
import com.minispring.stereotype.Bean;
import com.minispring.stereotype.Configuration;
import com.minispring.stereotype.Conditional;
import com.minispring.stereotype.Condition;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Properties;

public abstract class AbstractApplicationContext implements ConfigurableApplicationContext {

    protected AbstractAutowireCapableBeanFactory beanFactory;
    protected Properties properties = new Properties();
    private long startupDate;
    private boolean active = false;
    private boolean closed = false;

    public AbstractApplicationContext() {
        this.beanFactory = createBeanFactory();
    }

    protected abstract AbstractAutowireCapableBeanFactory createBeanFactory();

    @Override
    public void refresh() {
        prepareRefresh();
        obtainFreshBeanFactory();
        invokeBeanFactoryPostProcessors();
        registerBeanPostProcessors();
        finishBeanFactoryInitialization();
    }

    protected void prepareRefresh() {
        this.startupDate = System.currentTimeMillis();
        System.out.println("[MiniSpring] Refreshing ApplicationContext...");
    }

    protected void obtainFreshBeanFactory() {
        Map<String, BeanDefinition> definitions = loadBeanDefinitions();
        for (Map.Entry<String, BeanDefinition> entry : definitions.entrySet()) {
            beanFactory.registerBeanDefinition(entry.getKey(), entry.getValue());
        }
        System.out.println("[MiniSpring] Loaded " + definitions.size() + " bean definitions");
    }

    protected abstract Map<String, BeanDefinition> loadBeanDefinitions();

    protected void invokeBeanFactoryPostProcessors() {
        String[] beanNames = beanFactory.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
            Class<?> clazz = bd.getBeanClass();
            if (clazz.isAnnotationPresent(Configuration.class)) {
                processConfigurationClass(clazz);
            }
        }
    }

    private void processConfigurationClass(Class<?> configClass) {
        String configBeanName = ClassPathBeanDefinitionScanner.determineBeanName(configClass);
        for (Method method : configClass.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Bean.class)) {
                Bean beanAnnotation = method.getAnnotation(Bean.class);
                String beanName = beanAnnotation.value().isEmpty()
                        ? method.getName()
                        : beanAnnotation.value();
                if (method.isAnnotationPresent(Conditional.class)) {
                    Conditional cond = method.getAnnotation(Conditional.class);
                    try {
                        Condition condition = cond.value().getDeclaredConstructor().newInstance();
                        if (!condition.matches()) continue;
                    } catch (Exception e) { continue; }
                }
                BeanDefinition bd = new BeanDefinition(method.getReturnType());
                bd.setFactoryBeanName(configBeanName);
                bd.setFactoryMethodName(method.getName());
                if (method.isAnnotationPresent(com.minispring.stereotype.Scope.class)) {
                    bd.setScope(method.getAnnotation(com.minispring.stereotype.Scope.class).value());
                }
                beanFactory.registerBeanDefinition(beanName, bd);
            }
        }
    }

    protected void registerBeanPostProcessors() {
        // Always register the AOP post-processor
        com.minispring.aop.AspectBeanPostProcessor aopProcessor = new com.minispring.aop.AspectBeanPostProcessor();
        beanFactory.addBeanPostProcessor(aopProcessor);

        String[] beanNames = beanFactory.getBeanDefinitionNames();

        // Eagerly instantiate @Aspect beans so advice is parsed before target beans
        for (String beanName : beanNames) {
            BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
            if (bd.getBeanClass().isAnnotationPresent(com.minispring.aop.Aspect.class)) {
                getBean(beanName);
            }
        }

        // Scan for user-defined BeanPostProcessors
        for (String beanName : beanNames) {
            BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
            if (BeanPostProcessor.class.isAssignableFrom(bd.getBeanClass())) {
                try {
                    BeanPostProcessor processor = (BeanPostProcessor) bd.getBeanClass().getDeclaredConstructor().newInstance();
                    beanFactory.addBeanPostProcessor(processor);
                } catch (Exception e) {
                    throw new BeansException("Failed to register BeanPostProcessor: " + beanName, e);
                }
            }
        }
    }

    protected void finishBeanFactoryInitialization() {
        String[] beanNames = beanFactory.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
            if (bd.isSingleton() && !bd.isLazyInit()
                    && !BeanPostProcessor.class.isAssignableFrom(bd.getBeanClass())) {
                getBean(beanName);
            }
        }
        this.active = true;
        System.out.println("[MiniSpring] ApplicationContext started in " + (System.currentTimeMillis() - startupDate) + "ms");
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        System.out.println("[MiniSpring] Closing ApplicationContext...");
        for (String beanName : beanFactory.getBeanDefinitionNames()) {
            Object instance = beanFactory.getSingleton(beanName);
            if (instance != null) {
                beanFactory.invokeDestroyMethods(instance, beanName);
            }
        }
        this.active = false;
    }

    @Override
    public void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::close));
    }

    @Override
    public Object getBean(String name) {
        return beanFactory.getBean(name);
    }

    @Override
    public <T> T getBean(String name, Class<T> requiredType) {
        return beanFactory.getBean(name, requiredType);
    }

    @Override
    public <T> T getBean(Class<T> requiredType) {
        return beanFactory.getBean(requiredType);
    }

    @Override
    public boolean containsBean(String name) {
        return beanFactory.containsBean(name);
    }

    @Override
    public String getApplicationName() {
        return getClass().getSimpleName();
    }

    @Override
    public long getStartupDate() {
        return startupDate;
    }

    public boolean isActive() {
        return active;
    }
}
