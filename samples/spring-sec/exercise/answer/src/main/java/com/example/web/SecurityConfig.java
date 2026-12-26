package com.example.web;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    /** 狭いものを上に書く。CSRF の対策は、消さなければ有効なので、何も書かない */
    @Bean
    SecurityFilterChain security(HttpSecurity http) {
        return http
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/orders/*/approval").hasRole("MANAGER")
                        .requestMatchers("/orders/**").hasAnyRole("STAFF", "MANAGER")
                        .anyRequest().denyAll())
                .formLogin(withDefaults())
                .build();
    }

    @Bean
    UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("sato").password(encoder.encode("sato-pass")).roles("STAFF").build(),
                User.withUsername("tanaka").password(encoder.encode("tanaka-pass")).roles("STAFF").build(),
                User.withUsername("suzuki").password(encoder.encode("suzuki-pass")).roles("MANAGER").build());
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
