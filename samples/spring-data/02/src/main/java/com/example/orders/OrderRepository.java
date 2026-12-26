package com.example.orders;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, String> {
    /** 名前から、SQL が作られる */
    List<Order> findByStatusAndOrderDateGreaterThanEqualOrderByOrderNo(String status, LocalDate from);

    /** 長くなるなら、自分で書く。表ではなく、クラスの名前で書く(JPQL) */
    @Query("SELECT o FROM Order o WHERE o.customer.name LIKE :name ORDER BY o.orderNo")
    List<Order> searchByCustomerName(String name);
}
