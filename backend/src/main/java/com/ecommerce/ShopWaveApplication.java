package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
public class ShopWaveApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopWaveApplication.class, args);
        System.out.println("""
                
                ╔══════════════════════════════════════╗
                ║   ShopWave E-Commerce API Started!   ║
                ║   http://localhost:8080/api           ║
                ║   H2 Console: /api/h2-console         ║
                ╚══════════════════════════════════════╝
                """);
    }
}
