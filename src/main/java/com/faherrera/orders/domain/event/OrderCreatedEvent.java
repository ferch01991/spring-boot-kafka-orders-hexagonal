package com.faherrera.orders.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderCreatedEvent(
        String eventId,
        String orderId,
        String customerName,
        LocalDateTime occurredOn
) {
    public static OrderCreatedEvent fromOrder(com.faherrera.orders.domain.model.Order order) {
        return new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                order.getId(),
                order.getCustomerName(),
                LocalDateTime.now()
        );
    }
}
