package com.megpush.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "pushplus")
public class AppConfig {
    private String token;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
