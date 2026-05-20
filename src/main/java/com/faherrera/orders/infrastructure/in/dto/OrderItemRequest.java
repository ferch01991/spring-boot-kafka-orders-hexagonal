package com.faherrera.orders.infrastructure.in.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class OrderItemRequest {

    @NotBlank(message = "The name is required")
    private String productName;

    @NotNull(message = "The quantity is required")
    @Min(value = 1, message = "The minimum quantity must be 1")
    private Integer quantity;

    @NotNull(message = "The price is required")
    @Min(value = 0, message = "The price can not be negative")
    private Double price;

}
