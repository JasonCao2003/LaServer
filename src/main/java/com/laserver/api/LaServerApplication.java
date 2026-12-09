package com.laserver.api;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.laserver.api.mapper")
public class LaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LaServerApplication.class, args);
    }
}
