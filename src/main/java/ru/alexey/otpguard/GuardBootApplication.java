package ru.alexey.otpguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GuardBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(GuardBootApplication.class, args);
    }
}
