package com.example.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    private String orderNo;
    private String status;

    protected Order() {
    }

    public void close() {
        status = "CLOSED";
    }

    public String getStatus() {
        return status;
    }
}
