package com.faherrera.orders.infrastructure.in.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    @NotBlank(message = "The new status is required")
    private String status;
}
