package com.faherrera.orders.infrastructure.in.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Getter
@Setter
public class OrderRequest {
    @NotBlank(message = "The customer_name is necessary")
    private String customerName;
    @NotBlank(message = "The email is necessary")
    private String email;
    @NotBlank(message = "The status is necessary")
    private String status;

    @NotEmpty(message = "The order must contain at least one item")
    @Valid
    private List<OrderItemRequest> items;
}
