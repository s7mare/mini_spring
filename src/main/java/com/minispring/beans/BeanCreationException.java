package com.minispring.beans;

public class BeanCreationException extends BeansException {

    public BeanCreationException(String beanName, Throwable cause) {
        super("Error creating bean with name '" + beanName + "'", cause);
    }
}
