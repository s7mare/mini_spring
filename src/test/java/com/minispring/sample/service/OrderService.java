package com.minispring.sample.service;

import com.minispring.stereotype.Component;
import com.minispring.stereotype.Value;

@Component
public class OrderService {

    @Value("${app.name}")
    private String appName;

    public String createOrder(String item) {
        return "Order{app=" + appName + ", item='" + item + "', status='CREATED'}";
    }
}
