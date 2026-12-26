package com.example.orders;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OrdersApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrdersApplication.class, args);
    }

    @Bean
    CommandLineRunner show(OrdersProperties orders, Environment environment) {
        return args -> {
            System.out.println("プロファイル: " + String.join(",", environment.getActiveProfiles()));
            System.out.println("  送料         : " + orders.fee() + " 円(" + orders.freeFrom() + " 円以上で無料)");
            System.out.println("  倉庫の接続先 : " + orders.warehouseUrl());
            System.out.println("  待つ時間     : " + orders.timeout().toSeconds() + " 秒");
        };
    }
}
