
package com.example.quiz.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.quiz.entity.Student;
import com.example.quiz.repository.StudentRepository;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner createAdmin(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (studentRepository.findByEmail("admin@quiz.com").isEmpty()) {

                Student admin = new Student();

                admin.setName("Quiz Admin");
                admin.setEmail("admin@quiz.com");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setRole("ADMIN");

                studentRepository.save(admin);

                System.out.println("Admin account created successfully!");
            }
        };
    }
}

