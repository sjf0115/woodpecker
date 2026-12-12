package com.data.woodpecker;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.data.woodpecker", "com.woodpecker.core", "com.woodpecker.notification"})
@MapperScan({"com.data.woodpecker.mapper", "com.data.woodpecker.runner.command"})
public class WoodpeckerApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoodpeckerApplication.class, args);
    }
}
