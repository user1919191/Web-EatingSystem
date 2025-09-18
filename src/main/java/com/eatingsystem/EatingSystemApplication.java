package com.eatingsystem;

import com.eatingsystem.demos.config.AiConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.eatingsystem.demos.mapper")
@EnableConfigurationProperties(AiConfig.class)
@EnableScheduling
public class EatingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(EatingSystemApplication.class, args);
    }
}
