package com.minispring.sample.config;

import com.minispring.stereotype.Configuration;
import com.minispring.stereotype.Bean;

@Configuration
public class AppConfig {

    @Bean
    public String apiBaseUrl() {
        return "http://localhost:8080/api";
    }
}
