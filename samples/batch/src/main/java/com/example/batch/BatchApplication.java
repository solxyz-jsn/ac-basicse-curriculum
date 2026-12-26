package com.example.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BatchApplication {
    public static void main(String[] args) {
        // JobRunner が決めた終了コードを、OS に返す
        System.exit(SpringApplication.exit(SpringApplication.run(BatchApplication.class, args)));
    }
}
