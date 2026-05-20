package com.faherrera.orders.infrastructure.in.dto;

import lombok.Data;

@Data
public class OrderItemResponse {
    private String id;
    private String productName;
    private Integer quantity;
    private Double price;
}
