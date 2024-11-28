package com.home.latokenaibot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
@EnableAsync
public class AppConfig {

    public static final String CONTENT_TYPE = "application/json;charset=UTF-8";

    @Value("${cryptopanic.server}")
    private String server;

    @Value("${webclient.max-mem}")
    private int maxMem;

    @Bean
    public WebClient webClientCryptopanic() {
        return WebClient.builder()
                .baseUrl(server)
                .defaultHeader("content-type", "application/json")
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create().followRedirect(true)
                ))
                .codecs(codecs -> codecs
                        .defaultCodecs()
                        .maxInMemorySize(maxMem))
                .build();
    }

    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(
                        HttpClient.create().followRedirect(true)
                ))
                .codecs(codecs -> codecs
                        .defaultCodecs()
                        .maxInMemorySize(maxMem))
                .build();
    }

   /* @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }*/
}
