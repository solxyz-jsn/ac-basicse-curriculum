package com.example.order;

import com.example.order.api.OrderApi;
import com.example.order.model.NewOrder;
import com.example.order.model.Order;
import com.example.order.model.Status;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/** 人が書くのは、ここだけ。URL も、入力の検査の注釈も、作られた OrderApi の側にある */
@RestController
public class OrderController implements OrderApi {
    @Override
    public ResponseEntity<List<Order>> searchOrders(String customer, Integer limit) {
        return ResponseEntity.ok(List.of(sample("A001")));
    }

    @Override
    public ResponseEntity<Order> createOrder(NewOrder order) {
        return ResponseEntity.status(201).body(
                new Order("A005", order.getCustomer(), order.getOrderedOn(), order.getAmount(), Status.RECEIVED));
    }

    @Override
    public ResponseEntity<Order> getOrder(String orderNo) {
        return ResponseEntity.ok(sample(orderNo));
    }

    private Order sample(String no) {
        return new Order(no, "青葉商事", LocalDate.of(2026, 12, 1), 12000, Status.RECEIVED);
    }
}
