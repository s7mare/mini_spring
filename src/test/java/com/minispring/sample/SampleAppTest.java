package com.minispring.sample;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.sample.controller.UserController;
import org.junit.jupiter.api.Test;

class SampleAppTest {

    @Test
    void sampleAppShouldRunSuccessfully() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.sample");

        UserController controller = ctx.getBean(UserController.class);
        controller.run();

        ctx.close();
    }
}
