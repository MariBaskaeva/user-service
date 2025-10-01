package ru.baskaeva;

import org.springframework.boot.SpringApplication;
import ru.baskaeva.it.TestcontainersConfig;

public class TestUserServiceApiApplication {

    public static void main(String[] args) {
        SpringApplication.from(UserServiceApiApplication::main).with(TestcontainersConfig.class).run(args);
    }

}
