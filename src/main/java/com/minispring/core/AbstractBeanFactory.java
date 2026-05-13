package com.minispring.core;

import com.minispring.beans.BeansException;
import com.minispring.beans.NoSuchBeanDefinitionException;
import com.minispring.beans.BeanDefinition;
import com.minispring.beans.factory.BeanPostProcessor;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class AbstractBeanFactory extends DefaultSingletonBeanRegistry implements BeanFactory {

    private final List<BeanPostProcessor> beanPostProcessors = new CopyOnWriteArrayList<>();

    public abstract BeanDefinition getBeanDefinition(String beanName);

    protected abstract Object createBean(String beanName, BeanDefinition bd);

    @Override
    public Object getBean(String name) {
        return doGetBean(name);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getBean(String name, Class<T> requiredType) {
        Object bean = getBean(name);
        if (!requiredType.isInstance(bean)) {
            throw new BeansException("Bean named '" + name + "' is not of required type " + requiredType.getName());
        }
        return (T) bean;
    }

    @Override
    public <T> T getBean(Class<T> requiredType) {
        String[] beanNames = getBeanDefinitionNames();
        for (String beanName : beanNames) {
            BeanDefinition bd = getBeanDefinition(beanName);
            if (bd != null && requiredType.isAssignableFrom(bd.getBeanClass())) {
                return getBean(beanName, requiredType);
            }
        }
        throw new NoSuchBeanDefinitionException(requiredType.getName());
    }

    @Override
    public boolean containsBean(String name) {
        return containsSingleton(name) || getBeanDefinition(name) != null;
    }

    protected abstract String[] getBeanDefinitionNames();

    protected Object doGetBean(String name) {
        Object sharedInstance = getSingleton(name);
        if (sharedInstance != null) {
            return sharedInstance;
        }

        BeanDefinition bd = getBeanDefinition(name);
        if (bd == null) {
            throw new NoSuchBeanDefinitionException(name);
        }

        if (bd.isSingleton()) {
            Object singleton = createBean(name, bd);
            registerSingleton(name, singleton);
            return singleton;
        } else {
            return createBean(name, bd);
        }
    }

    public void addBeanPostProcessor(BeanPostProcessor processor) {
        beanPostProcessors.remove(processor);
        beanPostProcessors.add(processor);
    }

    public List<BeanPostProcessor> getBeanPostProcessors() {
        return beanPostProcessors;
    }
}
