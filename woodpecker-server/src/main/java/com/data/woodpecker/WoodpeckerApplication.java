package com.data.woodpecker;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.data.woodpecker.mapper")
public class WoodpeckerApplication {
    public static void main(String[] args) {
        SpringApplication.run(WoodpeckerApplication.class, args);
    }
}
