package com.faherrera.orders.infrastructure.in;

import com.faherrera.orders.application.port.in.OrderUseCase;
import com.faherrera.orders.domain.model.Order;
import com.faherrera.orders.infrastructure.in.dto.OrderRequest;
import com.faherrera.orders.infrastructure.in.dto.OrderResponse;
import com.faherrera.orders.infrastructure.in.dto.UpdateOrderStatusRequest;
import com.faherrera.orders.infrastructure.mapper.OrderMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderUseCase orderUseCase;
    private final OrderMapper orderMapper;

    public OrderController(OrderUseCase orderUseCase, OrderMapper orderMapper) {
        this.orderUseCase = orderUseCase;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    public ResponseEntity<Void> createOrder(@Valid @RequestBody OrderRequest orderRequest){
        System.out.println(orderRequest);
        orderUseCase.create(orderMapper.toOrder(orderRequest));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(){
        List<Order> orders = orderUseCase.findAll();
        List<OrderResponse> orderResponseList = orderMapper.toOrderResponseList(orders);
        return ResponseEntity.ok(orderResponseList);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {

        // Llamamos al caso de uso
        orderUseCase.updateStatus(id, request.getStatus());

        // Devolvemos 204 No Content (es la mejor práctica en REST para un PATCH exitoso que no devuelve cuerpo)
        return ResponseEntity.noContent().build();
    }
}
