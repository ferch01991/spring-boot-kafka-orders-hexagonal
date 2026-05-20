package com.faherrera.orders.steps;

import com.faherrera.orders.application.port.out.OrderRepository;
import com.faherrera.orders.domain.model.Order;
import com.faherrera.orders.infrastructure.in.messaging.dto.OrderStatusUpdatedMessage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.time.LocalDate;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;

public class ActualizarOrdenSteps {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    // La magia de Cucumber: extrae los valores entre comillas como parámetros {string}
    @Dado("que existe una orden guardada con el ID {string} y estado {string}")
    public void crearOrdenInicial(String orderId, String estadoInicial) {
        Order orden = new Order();
        orden.setId(orderId);
        orden.setStatus(estadoInicial);
        orden.setCustomerName("Cliente de Prueba BDD");
        orden.setEmail("test@ejemplo.com");
        orden.setCreatedAt(LocalDate.now());

        // Usamos el adaptador de salida para preparar la BD
        orderRepository.save(orden);
    }

    @Cuando("el sistema recibe un evento en Kafka para la orden {string} con el nuevo estado {string}")
    public void simularEventoKafka(String orderId, String nuevoEstado) {
        // Simulamos la llegada del mensaje al tópico
        OrderStatusUpdatedMessage mensaje = new OrderStatusUpdatedMessage(orderId, nuevoEstado);
        kafkaTemplate.send("order-status-updated-topic", orderId, mensaje);
    }

    @Entonces("la orden {string} debe actualizarse en la base de datos al estado {string}")
    public void verificarEstadoEnBaseDeDatos(String orderId, String estadoEsperado) {
        // Al ser asíncrono, usamos Awaitility igual que en JUnit
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            Order ordenActualizada = orderRepository.findById(orderId).orElse(null);

            // Validamos que el consumidor procesó el evento correctamente
            assertNotNull(ordenActualizada, "La orden debería existir");
            assertEquals(estadoEsperado, ordenActualizada.getStatus(),
                    "El estado en la BD no coincide con el evento de Kafka");
        });
    }
}
