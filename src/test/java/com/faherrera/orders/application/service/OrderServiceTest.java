package com.faherrera.orders.application.service;

import com.faherrera.orders.application.port.out.OrderRepository;
import com.faherrera.orders.domain.exception.DomainException;
import com.faherrera.orders.domain.exception.ErrorCode;
import com.faherrera.orders.domain.model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void givenExistingEmail_whenCreateOrder_thenThrowsDomainException(){
        Order newOrder = new Order();
        newOrder.setEmail("duplicado@test.com");

        when(orderRepository.existsByEmail("duplicado@test.com")).thenReturn(true);
        DomainException exception = assertThrows(
                DomainException.class,
                () -> orderService.create(newOrder)
        );

        assertEquals(ErrorCode.EMAIL_ALREADY_REGISTERED, exception.getErrorCode());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void givenValidOrder_whenCreateOrder_thenSavesSuccessfully() {
        Order newOrder = new Order();
        newOrder.setEmail("nuevo@test.com");

        when(orderRepository.existsByEmail("nuevo@test.com")).thenReturn(false);

        orderService.create(newOrder);

        verify(orderRepository, times(1)).save(newOrder);
    }

    @Test
    void givenExistingOrders_whenFindAll_thenReturnOrderList(){
        Order order1 = new Order();
        order1.setCustomerName("Test1");

        Order order2 = new Order();
        order2.setCustomerName("Test2");

        List<Order> mockOrderList = List.of(order1, order2);

        when(orderRepository.findAll()).thenReturn(mockOrderList);

        List<Order> result = orderService.findAll();

        assertEquals(2, result.size());
        assertEquals("Test1", result.get(0).getCustomerName());

        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void givenNoOrders_whenFindAll_thenReturnEmptyList() {
        when(orderRepository.findAll()).thenReturn(Collections.emptyList());

        List<Order> result = orderService.findAll();

        assertTrue(result.isEmpty());

        verify(orderRepository, times(1)).findAll();
    }
}
