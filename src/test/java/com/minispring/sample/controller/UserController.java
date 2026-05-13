package com.minispring.sample.controller;

import com.minispring.sample.service.UserService;
import com.minispring.sample.service.OrderService;
import com.minispring.stereotype.Autowired;
import com.minispring.stereotype.Qualifier;
import com.minispring.stereotype.Component;

@Component
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    @Qualifier("apiBaseUrl")
    private String apiBaseUrl;

    public void run() {
        System.out.println("========================================");
        System.out.println("  Mini Spring Sample Application");
        System.out.println("========================================");
        System.out.println("API Base URL: " + apiBaseUrl);
        System.out.println();

        System.out.println("--- UserService (JDK Proxy) ---");
        String user = userService.getUser(1L);
        System.out.println("Result: " + user);
        userService.saveUser("Bob");

        System.out.println();
        System.out.println("--- OrderService (CGLIB Proxy) ---");
        String order = orderService.createOrder("Laptop");
        System.out.println("Result: " + order);

        System.out.println();
        System.out.println("========================================");
        System.out.println("  Sample app completed successfully!");
        System.out.println("========================================");
    }
}
