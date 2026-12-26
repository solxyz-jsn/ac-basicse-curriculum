package com.example.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDate;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    private String orderNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_code")
    private Customer customer;

    private LocalDate orderDate;
    private String status;

    @Version
    private int version;

    /** JPA が使う。自分では呼ばない */
    protected Order() {
    }

    /** setter を並べず、業務の言葉のメソッドにする */
    public void ship() {
        if (!status.equals("RECEIVED")) {
            throw new IllegalStateException("出荷できない状態です: " + status);
        }
        status = "SHIPPED";
    }

    public String getOrderNo() {
        return orderNo;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public String getStatus() {
        return status;
    }

    public int getVersion() {
        return version;
    }

    @Override
    public String toString() {
        return orderNo + " " + orderDate + " " + status + " 版 " + version;
    }
}
