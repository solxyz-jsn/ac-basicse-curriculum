package com.example.orders;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByStatus(String status);

    @Modifying
    @Query("UPDATE Order o SET o.status = 'CLOSED' WHERE o.status = 'SHIPPED'")
    int closeAll();
}
