package com.faherrera.orders.domain.model;

import com.faherrera.orders.domain.exception.DomainException;
import com.faherrera.orders.domain.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    String id;
    String customerName;
    String email;
    String status;
    LocalDate createdAt;
    LocalDate updatedAt;

    // Relation
    private List<OrderItem> items = new ArrayList<>();

    // Business rule
    public void addItem(OrderItem orderItem){
        this.items.add(orderItem);
    }

    public void updateStatus(String newStatus) {
        if ("cancelled".equalsIgnoreCase(this.status)) {
            throw new DomainException(ErrorCode.INVALID_ORDER_STATUS, "Cannot change status of a cancelled order");
        }
        this.status = newStatus;
        this.updatedAt = LocalDate.now();
    }
}
