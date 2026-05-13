package com.minispring.core;

import com.minispring.beans.*;
import com.minispring.beans.factory.BeanPostProcessor;
import com.minispring.stereotype.Autowired;
import com.minispring.stereotype.Qualifier;
import com.minispring.stereotype.Value;
import com.minispring.stereotype.PostConstruct;
import com.minispring.stereotype.PreDestroy;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractAutowireCapableBeanFactory extends AbstractBeanFactory {

    private final Map<String, BeanDefinition> beanDefinitionMap = new ConcurrentHashMap<>(64);
    private final Set<String> singletonsCurrentlyInCreation = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public void registerBeanDefinition(String beanName, BeanDefinition bd) {
        beanDefinitionMap.put(beanName, bd);
    }

    @Override
    public BeanDefinition getBeanDefinition(String beanName) {
        return beanDefinitionMap.get(beanName);
    }

    @Override
    public String[] getBeanDefinitionNames() {
        return beanDefinitionMap.keySet().toArray(new String[0]);
    }

    public Map<String, BeanDefinition> getBeanDefinitionMap() {
        return beanDefinitionMap;
    }

    @Override
    protected Object createBean(String beanName, BeanDefinition bd) {
        if (singletonsCurrentlyInCreation.contains(beanName)) {
            throw new CircularDependencyException(beanName, String.join(",", singletonsCurrentlyInCreation));
        }
        singletonsCurrentlyInCreation.add(beanName);

        try {
            Object instance = createBeanInstance(bd);
            populateBean(beanName, bd, instance);
            instance = initializeBean(beanName, instance, bd);
            return instance;
        } catch (BeansException e) {
            throw e;
        } catch (Exception e) {
            throw new BeanCreationException(beanName, e);
        } finally {
            singletonsCurrentlyInCreation.remove(beanName);
        }
    }

    protected Object createBeanInstance(BeanDefinition bd) throws Exception {
        // @Bean factory method
        if (bd.getFactoryMethodName() != null) {
            Object configInstance = getBean(bd.getFactoryBeanName());
            Method factoryMethod = configInstance.getClass().getDeclaredMethod(bd.getFactoryMethodName());
            factoryMethod.setAccessible(true);
            return factoryMethod.invoke(configInstance);
        }
        // Standard constructor instantiation
        Class<?> beanClass = bd.getBeanClass();
        Constructor<?>[] constructors = beanClass.getDeclaredConstructors();
        Constructor<?> autowiredConstructor = null;
        for (Constructor<?> ctor : constructors) {
            if (ctor.isAnnotationPresent(Autowired.class)) {
                autowiredConstructor = ctor;
                break;
            }
        }
        if (autowiredConstructor != null) {
            return instantiateWithConstructor(autowiredConstructor);
        }
        Constructor<?> noArg = beanClass.getDeclaredConstructor();
        noArg.setAccessible(true);
        return noArg.newInstance();
    }

    private Object instantiateWithConstructor(Constructor<?> ctor) throws Exception {
        ctor.setAccessible(true);
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            args[i] = getBean(paramTypes[i]);
        }
        return ctor.newInstance(args);
    }

    protected void populateBean(String beanName, BeanDefinition bd, Object instance) throws Exception {
        applyFieldAutowired(beanName, instance);
        applyFieldValue(instance);
    }

    private void applyFieldAutowired(String beanName, Object instance) throws Exception {
        Class<?> clazz = instance.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Autowired.class)) {
                field.setAccessible(true);
                Object dependency;
                Qualifier qualifier = field.getAnnotation(Qualifier.class);
                if (qualifier != null && !qualifier.value().isEmpty()) {
                    dependency = getBean(qualifier.value());
                } else {
                    try {
                        dependency = getBean(field.getType());
                    } catch (NoSuchBeanDefinitionException e) {
                        // Fallback: try by field name
                        dependency = getBean(field.getName());
                    }
                }
                field.set(instance, dependency);
            }
        }
    }

    private void applyFieldValue(Object instance) throws Exception {
        Class<?> clazz = instance.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Value.class)) {
                field.setAccessible(true);
                Value valueAnn = field.getAnnotation(Value.class);
                String placeholder = valueAnn.value();
                String resolved = resolvePlaceholder(placeholder);
                Object convertedValue = convertValueIfNeeded(field.getType(), resolved);
                field.set(instance, convertedValue);
            }
        }
    }

    protected String resolvePlaceholder(String placeholder) {
        if (placeholder.startsWith("${") && placeholder.endsWith("}")) {
            String key = placeholder.substring(2, placeholder.length() - 1);
            return getProperty(key);
        }
        return placeholder;
    }

    protected String getProperty(String key) {
        return null;
    }

    private Object convertValueIfNeeded(Class<?> type, String value) {
        if (value == null) return null;
        if (type == String.class) return value;
        if (type == int.class || type == Integer.class) return Integer.parseInt(value);
        if (type == long.class || type == Long.class) return Long.parseLong(value);
        if (type == boolean.class || type == Boolean.class) return Boolean.parseBoolean(value);
        if (type == double.class || type == Double.class) return Double.parseDouble(value);
        return value;
    }

    protected Object initializeBean(String beanName, Object instance, BeanDefinition bd) throws Exception {
        for (BeanPostProcessor processor : getBeanPostProcessors()) {
            instance = processor.postProcessBeforeInitialization(instance, beanName);
        }

        invokeInitMethod(instance, bd);

        for (BeanPostProcessor processor : getBeanPostProcessors()) {
            instance = processor.postProcessAfterInitialization(instance, beanName);
        }

        return instance;
    }

    protected void invokeInitMethod(Object instance, BeanDefinition bd) throws Exception {
        Class<?> clazz = instance.getClass();
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(PostConstruct.class)) {
                method.setAccessible(true);
                method.invoke(instance);
            }
        }
    }

    public void invokeDestroyMethods(Object instance, String beanName) {
        Class<?> clazz = instance.getClass();
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(PreDestroy.class)) {
                try {
                    method.setAccessible(true);
                    method.invoke(instance);
                } catch (Exception e) {
                    System.err.println("Error invoking @PreDestroy on " + beanName + ": " + e.getMessage());
                }
            }
        }
    }

    protected Set<String> getSingletonsCurrentlyInCreation() {
        return singletonsCurrentlyInCreation;
    }
}
