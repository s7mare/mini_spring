package com.minispring.beans;

public class CircularDependencyException extends BeansException {

    public CircularDependencyException(String beanName, String dependencyName) {
        super("Circular dependency detected: '" + beanName + "' -> '" + dependencyName + "'");
    }
}
