package com.minispring.unit;

import com.minispring.stereotype.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AnnotationTest {

    @Component
    static class DefaultComponent {}

    @Component("testBean")
    static class NamedComponent {}

    @Test
    void componentShouldHaveRetentionRuntime() {
        assertTrue(Component.class.isAnnotationPresent(java.lang.annotation.Retention.class));
        assertEquals(java.lang.annotation.RetentionPolicy.RUNTIME,
            Component.class.getAnnotation(java.lang.annotation.Retention.class).value());
    }

    @Test
    void componentDefaultValueShouldBeEmpty() throws Exception {
        Component c = DefaultComponent.class.getAnnotation(Component.class);
        assertEquals("", c.value());
    }

    @Test
    void componentNamedValue() throws Exception {
        Component c = NamedComponent.class.getAnnotation(Component.class);
        assertEquals("testBean", c.value());
    }

    @Test
    void scopeDefaultShouldBeSingleton() throws Exception {
        assertEquals("singleton", Scope.class.getMethod("value").getDefaultValue());
    }
}
