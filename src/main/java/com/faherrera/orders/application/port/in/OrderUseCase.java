package com.faherrera.orders.application.port.in;

import com.faherrera.orders.domain.model.Order;
import com.faherrera.orders.domain.model.OrderItem;

import java.util.List;

public interface OrderUseCase {

    void create(Order order);
    List<Order> findAll();
    void addItemToOrder(String Id, OrderItem item);
    Order findById(String Id);
    void updateStatus(String Id, String status);

}
