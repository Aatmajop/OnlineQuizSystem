package com.quizsystem.web;

import com.quizsystem.util.DatabaseInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.quizsystem")
public class OnlineQuizWebApplication {
    public static void main(String[] args) {
        DatabaseInitializer.initialize();
        SpringApplication.run(OnlineQuizWebApplication.class, args);
    }
}
