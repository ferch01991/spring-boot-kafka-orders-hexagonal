package com.faherrera.orders.infrastructure.in;

import com.faherrera.orders.application.port.in.OrderUseCase;
import com.faherrera.orders.domain.model.Order;
import com.faherrera.orders.infrastructure.in.dto.OrderRequest;
import com.faherrera.orders.infrastructure.in.dto.OrderResponse;
import com.faherrera.orders.infrastructure.mapper.OrderMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderUseCase orderUseCase;

    @MockitoBean
    private OrderMapper orderMapper;

    @Test
    void givenValidRequest_whenCreateOrder_thenReturn201Created() throws Exception {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setCustomerName("Name");
        orderRequest.setEmail("test@test.com");
        orderRequest.setStatus("active");

        Order mockOrder = new Order();
        when(orderMapper.toOrder(any(OrderRequest.class))).thenReturn(mockOrder);

        doNothing().when(orderUseCase).create(mockOrder);
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated());

        verify(orderUseCase, times(1)).create(mockOrder);
    }

    @Test
    void givenOrdersExists_whenGetAllOrders_thenReturn200AndList() throws Exception {
        Order mockOrder = new Order();
        mockOrder.setCustomerName("Fernando");

        OrderResponse mockResponse = new OrderResponse();
        mockResponse.setCustomerName("Fernando");

        when(orderUseCase.findAll()).thenReturn(List.of(mockOrder));
        when(orderMapper.toOrderResponseList(any())).thenReturn(List.of(mockResponse));

        mockMvc.perform(get("/orders")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].customerName").value("Fernando"));
    }

}