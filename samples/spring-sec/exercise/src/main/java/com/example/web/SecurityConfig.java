package com.example.web;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http) {
        return http
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/orders/**").permitAll()
                        .anyRequest().permitAll())
                .formLogin(withDefaults())
                .csrf(c -> c.disable())
                .build();
    }

    @Bean
    UserDetailsService users() {
        return new InMemoryUserDetailsManager(
                User.withUsername("sato").password("{noop}sato-pass").roles("STAFF").build(),
                User.withUsername("tanaka").password("{noop}tanaka-pass").roles("STAFF").build(),
                User.withUsername("suzuki").password("{noop}suzuki-pass").roles("MANAGER").build());
    }
}
