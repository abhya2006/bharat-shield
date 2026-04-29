package com.bharatshield;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BharatShieldApplication implements CommandLineRunner {
    @Value("${app.developer}")
    private String developerName;

    public static void main(String[] args) {
        SpringApplication.run(BharatShieldApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("BharatShield Spring Boot developer: " + developerName);
    }
}
