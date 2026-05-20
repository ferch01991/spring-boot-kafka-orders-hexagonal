package com.faherrera.orders.infrastructure.in.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OrderResponse {
    private String id;
    private String customerName;
    private String email;
    private String status;
    private LocalDate updatedAt;

    private List<OrderItemResponse> items;
}
