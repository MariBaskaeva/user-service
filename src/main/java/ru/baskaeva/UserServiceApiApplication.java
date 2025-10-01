package ru.baskaeva;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class UserServiceApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApiApplication.class, args);
    }
}
