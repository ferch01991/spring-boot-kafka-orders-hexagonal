package com.faherrera.orders.steps;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

// 1. La anotación mágica
@CucumberContextConfiguration
// 2. Le decimos que levante toda la aplicación Spring Boot para el test
@SpringBootTest
// 3. Nos traemos el Kafka en memoria para los tests BDD!
@EmbeddedKafka(
        partitions = 1,
        topics = {"order-created-topic", "order-status-updated-topic"},
        brokerProperties = { "listeners=PLAINTEXT://localhost:0", "port=0" }
)
// 4. (Opcional pero recomendado) Para que use el application-test.yml si lo tienes
@ActiveProfiles("test")
public class CucumberSpringConfiguration {
}
