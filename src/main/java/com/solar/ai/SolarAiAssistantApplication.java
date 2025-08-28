package com.solar.ai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@MapperScan("com.solar.ai.mapper")
public class SolarAiAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(SolarAiAssistantApplication.class, args);
    }
}
