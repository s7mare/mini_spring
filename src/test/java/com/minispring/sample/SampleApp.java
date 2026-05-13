package com.minispring.sample;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.sample.controller.UserController;

public class SampleApp {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.sample");

        UserController controller = ctx.getBean(UserController.class);
        controller.run();

        ctx.close();
    }
}
