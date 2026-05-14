package com.example.optical;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.example.optical.mapper")
@SpringBootApplication
public class OpticalShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpticalShopApplication.class, args);
    }
}
