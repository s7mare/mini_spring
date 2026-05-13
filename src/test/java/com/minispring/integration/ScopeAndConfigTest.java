package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
@Scope("prototype")
class PrototypeBean {}

@Configuration
class TestConfig {
    @Bean
    public String appTitle() {
        return "Mini Spring via @Bean";
    }
}

class ScopeAndConfigTest {

    @Test
    void prototypeShouldCreateNewInstanceEachTime() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        PrototypeBean b1 = ctx.getBean(PrototypeBean.class);
        PrototypeBean b2 = ctx.getBean(PrototypeBean.class);
        assertNotSame(b1, b2);

        ctx.close();
    }

    @Test
    void configurationBeanShouldBeRegistered() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        String title = ctx.getBean("appTitle", String.class);
        assertEquals("Mini Spring via @Bean", title);

        ctx.close();
    }
}
