
package com.example.quiz.config;

import org.springframework.context.annotation.Bean;


import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;



@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
        .csrf(csrf -> csrf.spa())

            .securityContext(context -> context
                .securityContextRepository(securityContextRepository())
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )

            .authorizeHttpRequests(auth -> auth

                // Public access
                .requestMatchers(
                    "/",
                    "/welcome.html",
                    "/student.html",
                    "/admin-login.html",
                    "/admin-login.css",
                    "/style.css",
                    "/script.js",
                    "/welcome.css",
                    "/students/student-login",
                    "/students/admin-login",
                    "/students/register",
                    "/csrf"
                ).permitAll()
             // Protect Admin Dashboard files
                .requestMatchers("/admin.html", "/admin.css").hasRole("ADMIN")
                // Admin-only operations
                .requestMatchers(HttpMethod.POST, "/api/subjects").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/subjects/**").hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/exams").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/exams/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/exams/**").hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/questions").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/questions/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/questions/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/questions").hasRole("ADMIN")

                .requestMatchers("/exam-attempts/admin/**").hasRole("ADMIN")
                .requestMatchers("/students").hasRole("ADMIN")

                // Student-only exam operations
                .requestMatchers("/exam-attempts/**").hasRole("STUDENT")

                // Public read access for exam selection
                .requestMatchers(HttpMethod.GET, "/api/subjects/**").hasAnyRole("STUDENT", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/exams/**").hasAnyRole("STUDENT", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/questions/subject/**").hasAnyRole("STUDENT", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/students/logout").authenticated()

                .requestMatchers(HttpMethod.GET, "/students").hasRole("ADMIN")
                // All other requests require authentication
                .anyRequest().authenticated()
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }
    
    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}
