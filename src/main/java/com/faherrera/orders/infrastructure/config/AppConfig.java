package com.faherrera.orders.infrastructure.config;

import com.faherrera.orders.application.port.in.OrderUseCase;
import com.faherrera.orders.application.port.out.OrderEventPublisher;
import com.faherrera.orders.application.port.out.OrderRepository;
import com.faherrera.orders.application.service.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    OrderUseCase createOrderUseCase(OrderRepository orderRepository, OrderEventPublisher eventPublisher){
        return new OrderService(orderRepository, eventPublisher);
    }
}
