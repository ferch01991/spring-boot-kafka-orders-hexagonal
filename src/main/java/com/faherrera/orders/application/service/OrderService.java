package com.faherrera.orders.application.service;

import com.faherrera.orders.application.port.in.OrderUseCase;
import com.faherrera.orders.application.port.out.OrderEventPublisher;
import com.faherrera.orders.application.port.out.OrderRepository;
import com.faherrera.orders.domain.event.OrderCreatedEvent;
import com.faherrera.orders.domain.exception.DomainException;
import com.faherrera.orders.domain.exception.ErrorCode;
import com.faherrera.orders.domain.model.Order;
import com.faherrera.orders.domain.model.OrderItem;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class OrderService implements OrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;

    public OrderService(
            OrderRepository orderRepository,
            OrderEventPublisher eventPublisher
    ) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void create(Order order) {
        if (orderRepository.existsByEmail(order.getEmail())) {
            throw new DomainException(ErrorCode.EMAIL_ALREADY_REGISTERED, "The email " + order.getEmail() + " already exist!.");
        }
        orderRepository.save(order);
        OrderCreatedEvent event = OrderCreatedEvent.fromOrder(order);
        eventPublisher.publish(event);
    }

    @Override
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    @Override
    public void addItemToOrder(String Id, OrderItem item) {
        Order order = orderRepository.findById(Id)
                .orElseThrow(() -> new DomainException(
                        ErrorCode.INVALID_ORDER_STATUS, // Asegúrate de tener este código en tu enum
                        "The order with ID " + Id + " does not exist."
                ));

        // 2. VALIDAR (Reglas de Negocio):
        // Protegemos el estado del agregado. Por ejemplo, no dejamos alterar una orden ya completada.
        if ("shipped".equalsIgnoreCase(order.getStatus()) || "completed".equalsIgnoreCase(order.getStatus())) {
            throw new DomainException(
                    ErrorCode.INVALID_ORDER_STATUS,
                    "Cannot add items to an order with status: " + order.getStatus()
            );
        }

        // 3. DELEGAR: Le pasamos la responsabilidad a la clase de Dominio
        order.addItem(item);

        // (Opcional) Si tuvieras un total, el dominio lo recalcularía aquí:
        // order.calculateTotal();

        // 4. GUARDAR: Persistimos el agregado completo.
        // Hibernate hará un UPDATE a 'orders' (si cambió algo como el total) y un INSERT en 'order_items'.
        orderRepository.save(order);

    }

    @Override
    public Order findById(String Id) {
        return null;
    }

    @Transactional(readOnly = true)
    @Override
    public void updateStatus(String Id, String status) {
        Order order = orderRepository.findById(Id)
                .orElseThrow(() -> new DomainException(ErrorCode.ORDER_NOT_FOUND, "The order with ID " + Id + " does not exist."));

        order.updateStatus(status);
        orderRepository.save(order);
    }
}
