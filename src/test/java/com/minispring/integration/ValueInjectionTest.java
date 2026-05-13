package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.Value;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
class AppInfo {
    @Value("${app.name}")
    private String name;

    @Value("${app.version}")
    private String version;

    @Value("${app.max-size}")
    private int maxSize;

    public String getName() { return name; }
    public String getVersion() { return version; }
    public int getMaxSize() { return maxSize; }
}

class ValueInjectionTest {

    @Test
    void shouldInjectPropertyValues() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        AppInfo info = ctx.getBean(AppInfo.class);
        assertEquals("MiniSpring", info.getName());
        assertEquals("1.0.0", info.getVersion());
        assertEquals(100, info.getMaxSize());

        ctx.close();
    }
}
