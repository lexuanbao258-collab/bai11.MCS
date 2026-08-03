package com.example.pharmacyredis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class PharmacyRedisApplication {

    public static void main(String[] args) {
        SpringApplication.run(PharmacyRedisApplication.class, args);
    }
}
