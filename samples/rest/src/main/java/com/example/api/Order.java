package com.example.api;

public record Order(int id, String customerCode, int quantity, String status) {
    Order withStatus(String next) {
        return new Order(id, customerCode, quantity, next);
    }
}
