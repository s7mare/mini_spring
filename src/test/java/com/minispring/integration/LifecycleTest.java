package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.PostConstruct;
import com.minispring.stereotype.PreDestroy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
class LifecycleBean {
    private boolean initialized = false;
    private boolean destroyed = false;

    @PostConstruct
    void init() { initialized = true; }

    @PreDestroy
    void cleanup() { destroyed = true; }

    boolean isInitialized() { return initialized; }
    boolean isDestroyed() { return destroyed; }
}

class LifecycleTest {

    @Test
    void shouldInvokePostConstructAndPreDestroy() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        LifecycleBean bean = ctx.getBean(LifecycleBean.class);
        assertTrue(bean.isInitialized());
        assertFalse(bean.isDestroyed());

        ctx.close();
        assertTrue(bean.isDestroyed());
    }
}
