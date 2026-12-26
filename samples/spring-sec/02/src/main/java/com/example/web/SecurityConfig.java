package com.example.web;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    // #region chain
    /** 上から順に見て、最初に合ったものだけが使われる */
    @Bean
    SecurityFilterChain security(HttpSecurity http) {
        return http
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/error").permitAll()    // 404 などの返事を作る、内部の URL
                        .requestMatchers(HttpMethod.POST, "/orders/*/approval").hasRole("MANAGER")
                        .requestMatchers("/orders/**").hasAnyRole("STAFF", "MANAGER")
                        .anyRequest().denyAll())          // 書き忘れた URL は、だれも使えない
                .httpBasic(withDefaults())
                .csrf(c -> c.disable())                   // この例は、ブラウザーから使わない(03 で説明)
                .build();
    }
    // #endregion chain

    @Bean
    UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("sato").password(encoder.encode("sato-pass")).roles("STAFF").build(),
                User.withUsername("tanaka").password(encoder.encode("tanaka-pass")).roles("STAFF").build(),
                User.withUsername("suzuki").password(encoder.encode("suzuki-pass")).roles("MANAGER").build());
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
