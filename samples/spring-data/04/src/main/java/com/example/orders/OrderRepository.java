package com.example.orders;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, String> {
    // #region fetch
    /** 得意先は、使うときに 1 件ずつ読む */
    List<Order> findAllByOrderByOrderNo();

    /** 得意先も、一緒に読む */
    @Query("SELECT o FROM Order o JOIN FETCH o.customer ORDER BY o.orderNo")
    List<Order> findAllWithCustomer();

    /** 同じことを、印で書く */
    @EntityGraph(attributePaths = "customer")
    List<Order> findByStatusOrderByOrderNo(String status);
    // #endregion fetch

    /** 明細をつないだうえで、2 件だけ読もうとする */
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.products ORDER BY o.orderNo")
    List<Order> findWithProducts(Limit limit);
}
