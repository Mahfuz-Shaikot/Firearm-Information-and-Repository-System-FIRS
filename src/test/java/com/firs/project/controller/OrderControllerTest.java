package com.firs.project.controller;

import com.firs.project.model.Order;
import com.firs.project.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import com.firs.project.config.SecurityConfig;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(OrderController.class)
@Import(SecurityConfig.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    @WithMockUser(username = "customer@test.com", roles = "CUSTOMER")
    void createOrderReturnsCreatedOrder() throws Exception {
        Order order = new Order();
        order.setStatus("Processing");
        order.setTotalAmount(45.0);
        when(orderService.createOrder(eq("customer@test.com"), anyList())).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                        .with(user("customer@test.com").roles("CUSTOMER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userEmail\":\"customer@test.com\",\"items\":[{\"name\":\"Sample Product\",\"qty\":2}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Processing"))
                .andExpect(jsonPath("$.totalAmount").value(45.0));
    }

    @Test
    @WithMockUser(username = "missing@test.com", roles = "CUSTOMER")
    void createOrderReturnsBadRequestWhenServiceRejectsOrder() throws Exception {
        when(orderService.createOrder(eq("missing@test.com"), anyList()))
                .thenThrow(new RuntimeException("User not found"));

        mockMvc.perform(post("/api/orders")
                        .with(user("missing@test.com").roles("CUSTOMER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userEmail\":\"missing@test.com\",\"items\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "customer@test.com", roles = "CUSTOMER")
    void getOrdersReturnsOrderList() throws Exception {
        Order order = new Order();
        order.setStatus("Processing");
        order.setTotalAmount(25.0);
        when(orderService.getOrdersForUser("customer@test.com")).thenReturn(List.of(order));

        mockMvc.perform(get("/api/orders")
                        .with(user("customer@test.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("Processing"));
    }
}
