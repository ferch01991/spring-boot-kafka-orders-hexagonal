package com.faherrera.orders.infrastructure.in.messaging;

import com.faherrera.orders.application.port.in.OrderUseCase;
import com.faherrera.orders.infrastructure.in.messaging.dto.OrderStatusUpdatedMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaOrderStatusConsumerAdapter {

    private final OrderUseCase orderUseCase;

    public KafkaOrderStatusConsumerAdapter(OrderUseCase orderUseCase) {
        this.orderUseCase = orderUseCase;
    }

    @KafkaListener(topics = "order-status-updated-topic", groupId = "orders-group")
    public void consumeStatusUpdate(OrderStatusUpdatedMessage message) {
        try {
            // Reutilizamos el caso de uso que ya creamos en el paso anterior
            orderUseCase.updateStatus(message.orderId(), message.newStatus());
        } catch (Exception e) {
            // Aquí iría la lógica de Dead Letter Queue (DLQ) o reintentos si falla
            System.err.println("Error procesando actualización de estado: " + e.getMessage());
        }
    }
}
