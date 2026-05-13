package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.Autowired;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
class GreetingService {
    public String greet() { return "Hello from Mini Spring!"; }
}

@Component
class GreetingController {
    @Autowired
    private GreetingService greetingService;
    public String handle() { return greetingService.greet(); }
}

class SmokeTest {

    @Test
    void shouldBootContainerAndInjectDependency() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        GreetingController controller = ctx.getBean(GreetingController.class);
        assertNotNull(controller);
        assertEquals("Hello from Mini Spring!", controller.handle());

        GreetingController controller2 = ctx.getBean(GreetingController.class);
        assertSame(controller, controller2);

        ctx.close();
    }
}
