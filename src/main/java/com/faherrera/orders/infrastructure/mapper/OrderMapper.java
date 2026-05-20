package com.faherrera.orders.infrastructure.mapper;

import com.faherrera.orders.domain.model.OrderItem;
import com.faherrera.orders.infrastructure.in.dto.OrderItemRequest;
import com.faherrera.orders.infrastructure.in.dto.OrderItemResponse;
import com.faherrera.orders.infrastructure.in.dto.OrderResponse;
import com.faherrera.orders.infrastructure.out.entities.OrderItemJPAEntity;
import com.faherrera.orders.infrastructure.out.entities.OrderJPAEntity;
import com.faherrera.orders.domain.model.Order;
import com.faherrera.orders.infrastructure.in.dto.OrderRequest;
import org.mapstruct.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Mapper(
        componentModel = "spring",
        imports = {UUID.class, LocalDate.class},
        collectionMappingStrategy = CollectionMappingStrategy.SETTER_PREFERRED,
        unmappedTargetPolicy = ReportingPolicy.WARN
)
public interface OrderMapper {
    @Mapping(target = "id", expression = "java(UUID.randomUUID().toString())")
    @Mapping(target = "createdAt", expression = "java(LocalDate.now())")
    @Mapping(target = "updatedAt", expression = "java(LocalDate.now())")
    @Mapping(target = "items", source = "items")
    Order toOrder(OrderRequest orderRequest);
    OrderJPAEntity toOrderEntity(Order order);

    Order toDomain(OrderJPAEntity orderJPAEntity);
    List<Order> toDomainList(List<OrderJPAEntity> entities);

    OrderResponse toOrderResponse(Order order);
    List<OrderResponse> toOrderResponseList(List<Order> orders);

    @Named("fromRequest")
    OrderItem toOrderItemDomain(OrderItemRequest itemRequest);

    OrderItemJPAEntity toOrderItemEntity(OrderItem item);

    @Named("fromEntity")
    OrderItem toOrderItemDomainFromEntity(OrderItemJPAEntity entity);

    OrderItemResponse toOrderItemResponse(OrderItem item);

    @IterableMapping(qualifiedByName = "fromRequest")
    List<OrderItem> toOrderItemList(List<OrderItemRequest> itemRequests);

    List<OrderItemJPAEntity> toOrderItemEntityList(List<OrderItem> items);
}
