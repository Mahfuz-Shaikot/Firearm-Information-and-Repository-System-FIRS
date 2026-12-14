package com.firs.project.service;

import com.firs.project.model.Order;
import com.firs.project.model.OrderItem;
import com.firs.project.model.Product;
import com.firs.project.model.User;
import com.firs.project.repository.OrderRepository;
import com.firs.project.repository.ProductRepository;
import com.firs.project.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrderCalculatesTotalAndConnectsOrderItems() {
        User user = new User();
        user.setEmail("customer@test.com");
        Product product = new Product();
        product.setName("Sample Product");
        product.setPrice(10.0);

        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));
        when(productRepository.findAllByNameIn(any())).thenReturn(List.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<Map<String, Object>> cart = List.of(Map.of("name", "Sample Product", "qty", 2));
        Order result = orderService.createOrder("customer@test.com", cart);

        assertSame(user, result.getUser());
        assertEquals("Processing", result.getStatus());
        assertEquals(45.0, result.getTotalAmount(), 0.001); // 2 x 10.00 plus one 25.00 fee
        assertEquals(1, result.getItems().size());
        OrderItem item = result.getItems().get(0);
        assertSame(result, item.getOrder());
        assertSame(product, item.getProduct());
        assertEquals(2, item.getQuantity());
        assertEquals(10.0, item.getPrice(), 0.001);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrderRejectsUnknownUser() {
        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder("missing@test.com", List.of()));

        assertEquals("User not found", exception.getMessage());
        verifyNoInteractions(productRepository, orderRepository);
    }

    @Test
    void createOrderRejectsUnknownProduct() {
        User user = new User();
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));
        when(productRepository.findAllByNameIn(any())).thenReturn(List.of());
        List<Map<String, Object>> cart = List.of(Map.of("name", "Missing Product", "qty", 1));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder("customer@test.com", cart));

        assertEquals("Product not found: Missing Product", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void getAllOrdersReturnsRepositoryResults() {
        List<Order> orders = List.of(new Order());
        when(orderRepository.findAll()).thenReturn(orders);

        assertSame(orders, orderService.getAllOrders());
    }

    @Test
    void createOrderRejectsNonPositiveQuantity() {
        User user = new User();
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));
        when(productRepository.findAllByNameIn(any())).thenReturn(List.of(
                createProduct("Sample Product", 10.0)));
        List<Map<String, Object>> cart = List.of(Map.of("name", "Sample Product", "qty", 0));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder("customer@test.com", cart));

        assertEquals("Quantity must be a positive integer", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    private Product createProduct(String name, double price) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        return product;
    }
}
