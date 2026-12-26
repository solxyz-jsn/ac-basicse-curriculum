package com.example.orders;

import java.util.Date;

/** 古い案件でよく見る形。日付は java.util.Date、値は getter で取り出す */
public class Order {
    private final String no;
    private final String customer;
    private final Date orderDate;
    private final int amount;

    public Order(String no, String customer, Date orderDate, int amount) {
        this.no = no;
        this.customer = customer;
        this.orderDate = orderDate;
        this.amount = amount;
    }

    public String getNo() {
        return no;
    }

    public String getCustomer() {
        return customer;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public int getAmount() {
        return amount;
    }
}
