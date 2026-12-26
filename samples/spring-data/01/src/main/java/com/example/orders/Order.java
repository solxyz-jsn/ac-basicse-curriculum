package com.example.orders;

import java.time.LocalDate;

/** orders の 1 行。MyBatis が、列の名前に合う setter で値を入れる */
public class Order {
    private String orderNo;
    private String customerCode;
    private LocalDate orderDate;
    private String status;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return orderNo + " " + customerCode + " " + orderDate + " " + status;
    }
}
