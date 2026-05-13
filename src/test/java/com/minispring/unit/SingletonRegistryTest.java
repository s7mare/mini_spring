package com.minispring.unit;

import com.minispring.core.DefaultSingletonBeanRegistry;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SingletonRegistryTest {

    @Test
    void shouldRegisterAndRetrieveSingleton() {
        DefaultSingletonBeanRegistry registry = new DefaultSingletonBeanRegistry();
        Object bean = new Object();
        registry.registerSingleton("test", bean);
        assertTrue(registry.containsSingleton("test"));
        assertSame(bean, registry.getSingleton("test"));
    }

    @Test
    void shouldReturnNullForMissingSingleton() {
        DefaultSingletonBeanRegistry registry = new DefaultSingletonBeanRegistry();
        assertNull(registry.getSingleton("missing"));
        assertFalse(registry.containsSingleton("missing"));
    }
}
