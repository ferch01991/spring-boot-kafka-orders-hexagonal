package com.faherrera.orders.infrastructure.in.messaging.dto;

public record OrderStatusUpdatedMessage(
        String orderId,
        String newStatus
) {
}
