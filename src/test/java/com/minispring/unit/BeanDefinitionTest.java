package com.minispring.unit;

import com.minispring.beans.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeanDefinitionTest {

    @Test
    void beanDefinitionShouldStoreBeanClassAndScope() {
        BeanDefinition bd = new BeanDefinition(String.class);
        assertEquals(String.class, bd.getBeanClass());
        assertEquals("singleton", bd.getScope());
    }

    @Test
    void beanDefinitionShouldDefaultToSingleton() {
        BeanDefinition bd = new BeanDefinition(String.class);
        assertTrue(bd.isSingleton());
        assertFalse(bd.isPrototype());
    }

    @Test
    void beanDefinitionScopePrototype() {
        BeanDefinition bd = new BeanDefinition(String.class);
        bd.setScope("prototype");
        assertTrue(bd.isPrototype());
        assertFalse(bd.isSingleton());
    }

    @Test
    void beanDefinitionShouldSupportInitDestroyMethods() {
        BeanDefinition bd = new BeanDefinition(String.class);
        bd.setInitMethodName("init");
        bd.setDestroyMethodName("cleanup");
        assertEquals("init", bd.getInitMethodName());
        assertEquals("cleanup", bd.getDestroyMethodName());
    }

    @Test
    void propertyValueShouldStoreKeyAndValue() {
        PropertyValue pv = new PropertyValue("name", "test");
        assertEquals("name", pv.getName());
        assertEquals("test", pv.getValue());
    }

    @Test
    void propertyValuesShouldSupportAddAndGet() {
        PropertyValues pvs = new PropertyValues();
        pvs.addPropertyValue(new PropertyValue("name", "test"));
        pvs.addPropertyValue(new PropertyValue("age", 18));
        assertNotNull(pvs.getPropertyValue("name"));
        assertNotNull(pvs.getPropertyValue("age"));
        assertNull(pvs.getPropertyValue("missing"));
        assertEquals(2, pvs.getPropertyValues().length);
    }

    @Test
    void beanReferenceShouldStoreReferencedBeanName() {
        BeanReference ref = new BeanReference("userService");
        assertEquals("userService", ref.getBeanName());
    }
}
