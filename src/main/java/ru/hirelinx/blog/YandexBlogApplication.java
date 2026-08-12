package ru.hirelinx.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
public class YandexBlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(YandexBlogApplication.class, args);
    }
}
