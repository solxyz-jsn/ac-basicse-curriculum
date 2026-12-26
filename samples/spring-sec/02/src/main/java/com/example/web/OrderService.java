package com.example.web;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    public record Order(String no, String owner, String status) {
    }

    private final Map<String, Order> orders = new ConcurrentHashMap<>(Map.of(
            "A001", new Order("A001", "sato", "受付"),
            "A002", new Order("A002", "tanaka", "受付")));

    // #region object
    /** 担当者は、自分の受注だけを見られる。課長は、全部を見られる */
    public Order find(String no, Authentication user) {
        Order order = orders.get(no);
        boolean manager = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));
        if (order == null || !(manager || order.owner().equals(user.getName()))) {
            // ほかの人の受注があることも、教えない
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return order;
    }

    /** URL の設定を間違えても、ここで止まる */
    @PreAuthorize("hasRole('MANAGER')")
    public Order approve(String no) {
        return orders.computeIfPresent(no, (k, o) -> new Order(k, o.owner(), "承認済"));
    }
    // #endregion object
}
