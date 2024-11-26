package com.home.latokenaibot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AppConfig {

    public static final String CONTENT_TYPE = "application/json;charset=UTF-8";

    @Value("${cryptopanic.server}")
    private String server;

    @Bean
    public WebClient webClient() {
        return WebClient.builder().baseUrl(server)
                .defaultHeader("content-type", "application/json")
                .build();
    }
}
