package com.faherrera.orders.application.service;

import com.faherrera.orders.application.port.out.OrderRepository;
import com.faherrera.orders.domain.model.Order;
import com.faherrera.orders.infrastructure.in.messaging.dto.OrderStatusUpdatedMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
// 1. Levantamos un Kafka en memoria en un puerto aleatorio para no chocar con Docker
@EmbeddedKafka(
        partitions = 1,
        brokerProperties = { "listeners=PLAINTEXT://localhost:0", "port=0" },
        topics = {"order-created-topic", "order-status-updated-topic"}
)
// 2. Limpiamos el contexto entre pruebas
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
// 3. Recomendado: Usar un application-test.yml para apuntar a una BD H2 en memoria
@ActiveProfiles("test")
public class OrderKafkaIntegrationTest {

    @Autowired private org.springframework.kafka.test.EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private OrderRepository orderRepository; // Usamos el puerto para consultar el resultado

    @Autowired
    private com.faherrera.orders.application.port.in.OrderUseCase orderUseCase;

    @Autowired
    private org.springframework.kafka.config.KafkaListenerEndpointRegistry registry;

    @BeforeEach
    void startListeners() {
        // ✅ Fuerza que todos los @KafkaListener estén activos antes de cada test
        registry.getListenerContainers()
                .forEach(container -> {
                    if (!container.isRunning()) {
                        container.start();
                    }
                });
    }

    @Test
    void shouldConsumeMessageAndUpdateOrderStatusInDatabase() {
        // ARRANGE (Preparar)
        // 1. Creamos una orden directamente en la BD con estado 'active'
        String orderId = UUID.randomUUID().toString();
        Order newOrder = new Order();
        newOrder.setId(orderId);
        newOrder.setStatus("active");
        newOrder.setCustomerName("Fernando Test");
        newOrder.setEmail("test@test.com");
        newOrder.setCreatedAt(LocalDate.now());
        newOrder.setUpdatedAt(LocalDate.now());

        orderRepository.save(newOrder);

        // 2. Preparamos el mensaje JSON que simula venir de Kafka
        OrderStatusUpdatedMessage message = new OrderStatusUpdatedMessage(orderId, "active");

        // ACT (Actuar)
        // 3. Enviamos el mensaje al tópico
        kafkaTemplate.send("order-status-updated-topic", orderId, message);

        // ASSERT (Comprobar)
        // 4. LA MAGIA: Esperamos como máximo 10 segundos, comprobando cada 100ms si la base de datos cambió.
        // Si usáramos Thread.sleep() sería un anti-patrón. Awaitility es elegante.
        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(100))
                .untilAsserted(() -> {
                    // Buscamos la orden y verificamos que el Consumer y el Service hicieron su trabajo
                    Order updatedOrder = orderRepository.findById(orderId).orElseThrow();
                    assertEquals("shipped", updatedOrder.getStatus(), "El estado debería haber cambiado a 'shipped'");
                });
    }

    @Test
    void shouldPublishEventToKafkaWhenOrderIsCreated() {
        // ✅ Sobreescribimos los deserializadores en las props del consumer de prueba
        var props = KafkaTestUtils.consumerProps("test-group", "true", embeddedKafkaBroker);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,   StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class); // JSON llega como String

        var consumer = new KafkaConsumer<String, String>(props);
        embeddedKafkaBroker.consumeFromAnEmbeddedTopic(consumer, "order-created-topic");

        // ARRANGE
        Order newOrder = new Order();
        newOrder.setId(UUID.randomUUID().toString());
        newOrder.setCustomerName("Arquitectura Hexagonal");
        newOrder.setStatus("active");
        newOrder.setEmail("test@test.com");

        // ACT
        orderUseCase.create(newOrder);

        // ASSERT
        var record = KafkaTestUtils.getSingleRecord(consumer, "order-created-topic");

        assertNotNull(record);
        assertEquals(newOrder.getId(), record.key(), "La llave del mensaje debe ser el ID de la orden");

        // Si quieres verificar también el contenido del valor:
        assertNotNull(record.value(), "El valor del mensaje no debería ser null");

        consumer.close();
    }
}
