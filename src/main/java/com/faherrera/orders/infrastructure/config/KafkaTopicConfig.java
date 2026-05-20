package com.faherrera.orders.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String TOPIC_ORDER_CREATED = "order-created-topic";
    public static final String TOPIC_ORDER_STATUS_UPDATED = "order-status-updated-topic";

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(TOPIC_ORDER_CREATED)
                .partitions(3) // 3 particiones es un buen estándar para balanceo de carga
                .replicas(1)   // 1 réplica para local (usar 3 en producción)
                .build();
    }

    @Bean
    public NewTopic orderStatusUpdatedTopic() {
        return TopicBuilder.name(TOPIC_ORDER_STATUS_UPDATED)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
