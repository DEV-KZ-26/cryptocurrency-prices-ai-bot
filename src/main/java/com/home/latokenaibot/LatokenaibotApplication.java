package com.home.latokenaibot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LatokenaibotApplication {

    public static void main(String[] args) {
        SpringApplication.run(LatokenaibotApplication.class, args);
    }

}
