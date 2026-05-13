package com.minispring.unit;

import com.minispring.beans.*;
import com.minispring.aop.AopConfigException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionTest {

    @Test
    void beansExceptionShouldPreserveMessage() {
        BeansException ex = new BeansException("test error");
        assertEquals("test error", ex.getMessage());
    }

    @Test
    void noSuchBeanDefinitionExceptionShouldPreserveBeanName() {
        NoSuchBeanDefinitionException ex = new NoSuchBeanDefinitionException("userService");
        assertTrue(ex.getMessage().contains("userService"));
    }

    @Test
    void beanCreationExceptionShouldWrapCause() {
        RuntimeException cause = new RuntimeException("root cause");
        BeanCreationException ex = new BeanCreationException("userService", cause);
        assertEquals(cause, ex.getCause());
        assertTrue(ex.getMessage().contains("userService"));
    }

    @Test
    void circularDependencyExceptionShouldContainBeanName() {
        CircularDependencyException ex = new CircularDependencyException("a", "b");
        assertTrue(ex.getMessage().contains("a"));
        assertTrue(ex.getMessage().contains("b"));
    }

    @Test
    void aopConfigExceptionShouldPreserveMessage() {
        AopConfigException ex = new AopConfigException("invalid expression");
        assertEquals("invalid expression", ex.getMessage());
    }
}
