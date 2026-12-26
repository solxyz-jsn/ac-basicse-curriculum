package com.example.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    private String code;
    private String name;

    protected Customer() {
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
