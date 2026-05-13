package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.*;
import com.minispring.beans.NoSuchBeanDefinitionException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AlwaysTrueCondition implements Condition {
    public boolean matches() { return true; }
}

class AlwaysFalseCondition implements Condition {
    public boolean matches() { return false; }
}

@Component
@Conditional(AlwaysTrueCondition.class)
class ConditionalTrueBean {
    public String value() { return "enabled"; }
}

@Component
@Conditional(AlwaysFalseCondition.class)
class ConditionalFalseBean {
    public String value() { return "disabled"; }
}

class ConditionalTest {

    @Test
    void shouldRegisterConditionalTrueBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        ConditionalTrueBean bean = ctx.getBean(ConditionalTrueBean.class);
        assertEquals("enabled", bean.value());

        ctx.close();
    }

    @Test
    void shouldSkipConditionalFalseBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        assertThrows(NoSuchBeanDefinitionException.class, () -> {
            ctx.getBean(ConditionalFalseBean.class);
        });

        ctx.close();
    }
}
