package com.example.todo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TodoListApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoListApplication.class, args);
    }

    @Bean
    CommandLineRunner seedTodos(TodoService todoService) {
        return args -> {
            todoService.add("Create a Spring Boot app", Priority.HIGH, null);
            todoService.add("Add your first todo", Priority.MEDIUM, null);
        };
    }
}
