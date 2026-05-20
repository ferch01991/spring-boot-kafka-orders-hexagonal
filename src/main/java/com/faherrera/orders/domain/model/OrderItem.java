package com.faherrera.orders.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {

    String id;
    String productName;
    Integer quantity;
    Double price;


}
