package com.firs.project.controller;

import com.firs.project.model.Order;
import com.firs.project.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public List<Order> getAllOrders(Principal principal) {
        if (principal == null) {
            throw new RuntimeException("Authentication required");
        }
        return orderService.getOrdersForUser(principal.getName());
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> payload,
                                         Principal principal) {
        try {
            if (principal == null) {
                throw new RuntimeException("Authentication required");
            }
            List<Map<String, Object>> cartItems = (List<Map<String, Object>>) payload.get("items");
            Order order = orderService.createOrder(principal.getName(), cartItems);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}