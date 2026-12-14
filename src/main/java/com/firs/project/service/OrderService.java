package com.firs.project.service;

import com.firs.project.model.Order;
import com.firs.project.model.OrderItem;
import com.firs.project.model.Product;
import com.firs.project.model.User;
import com.firs.project.repository.OrderRepository;
import com.firs.project.repository.ProductRepository;
import com.firs.project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersForUser(String email) {
        return orderRepository.findByUserEmail(email);
    }

    @Transactional
    public Order createOrder(String userEmail, List<Map<String, Object>> cartItems) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (cartItems == null || cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus("Processing");
        double total = 0;

        Set<String> productNames = cartItems.stream()
                .map(itemMap -> (String) itemMap.get("name"))
                .collect(Collectors.toSet());
        if (productNames.contains(null)) {
            throw new RuntimeException("Product name is required");
        }
        Map<String, Product> productsByName = productRepository.findAllByNameIn(productNames).stream()
                .collect(Collectors.toMap(Product::getName, product -> product));

        for (Map<String, Object> itemMap : cartItems) {
            String productName = (String) itemMap.get("name");
            Object quantityValue = itemMap.get("qty");
            if (!(quantityValue instanceof Number)) {
                throw new RuntimeException("Quantity must be a positive integer");
            }
            int quantity = ((Number) quantityValue).intValue();
            if (quantity < 1) {
                throw new RuntimeException("Quantity must be a positive integer");
            }
            if (((Number) quantityValue).doubleValue() != quantity) {
                throw new RuntimeException("Quantity must be a positive integer");
            }

            Product product = productsByName.get(productName);
            if (product == null) {
                throw new RuntimeException("Product not found: " + productName);
            }

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setPrice(product.getPrice());
            order.addItem(item);
            total += product.getPrice() * quantity;
        }

        // Add FFL fee ($25 per distinct item)
        total += cartItems.size() * 25;
        order.setTotalAmount(total);

        return orderRepository.save(order);
    }
}