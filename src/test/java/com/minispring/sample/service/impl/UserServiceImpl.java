package com.minispring.sample.service.impl;

import com.minispring.sample.service.UserService;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.PostConstruct;
import com.minispring.stereotype.PreDestroy;

@Component
public class UserServiceImpl implements UserService {

    @PostConstruct
    void init() {
        System.out.println("[Sample] UserServiceImpl initialized");
    }

    @PreDestroy
    void cleanup() {
        System.out.println("[Sample] UserServiceImpl destroyed");
    }

    @Override
    public String getUser(Long id) {
        return "User{id=" + id + ", name='Alice'}";
    }

    @Override
    public void saveUser(String name) {
        System.out.println("[Sample] Saving user: " + name);
    }
}
