package com.example.orders;

import com.example.notice.NoticeSender;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class OrdersApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrdersApplication.class, args);
    }

    /** 自分で Bean を作ると、自動構成のほうが引き下がる。--spring.profiles.active=mail で有効になる */
    @Configuration
    @Profile("mail")
    static class MailConfig {
        @Bean
        NoticeSender mailNoticeSender() {
            return () -> "メールで送る(自分で作った Bean)";
        }
    }
}
