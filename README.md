# Orders API - Practicando Java 17 y Spring Boot

Esta es una pequeña API diseñada para practicar conceptos modernos de desarrollo con **Java 17**, **Spring Boot 3**, y arquitecturas escalables. El proyecto implementa un sistema básico de gestión de órdenes utilizando **Arquitectura Hexagonal** (Puertos y Adaptadores), mensajería con **Kafka**, y persistencia en **PostgreSQL**.

## 🚀 Tecnologías y Herramientas

*   **Java 17**: Aprovechando las últimas características del lenguaje.
*   **Spring Boot 3.x**: Framework base para el desarrollo de la API.
*   **Apache Kafka**: Para la comunicación asíncrona y manejo de eventos de dominio.
*   **PostgreSQL**: Base de datos relacional para la persistencia de datos.
*   **Docker & Docker Compose**: Para levantar el entorno de infraestructura de forma sencilla.
*   **MapStruct**: Para el mapeo eficiente entre objetos de dominio, DTOs y entidades JPA.
*   **Lombok**: Para reducir el código repetitivo (boilerplate).
*   **Spring Data JPA**: Abstracción de persistencia.
*   **Springdoc-OpenAPI (Swagger)**: Documentación interactiva de la API.

## 🏗️ Arquitectura

El proyecto sigue los principios de la **Arquitectura Hexagonal**, dividiendo el código en:

*   **Domain**: Contiene la lógica de negocio pura, modelos y eventos (independiente de frameworks).
*   **Application**: Define los casos de uso (Use Cases) y los puertos (interfaces) de entrada y salida.
*   **Infrastructure**: Implementa los adaptadores para la base de datos, mensajería y controladores REST.

## 🛠️ Cómo empezar

### Requisitos previos

*   Java 17 instalado.
*   Maven 3.x.
*   Docker y Docker Compose.

### Levantar la Infraestructura

Usa Docker Compose para levantar PostgreSQL, Kafka y Kafka UI:

```bash
docker-compose up -d
```

Esto levantará:
*   **PostgreSQL**: puerto `5432`
*   **Kafka**: puerto `9092`
*   **Kafka UI**: puerto `8090` (Accede a [http://localhost:8090](http://localhost:8090) para ver tus tópicos).

### Ejecutar la Aplicación

```bash
./mvnw spring-boot:run
```

La API estará disponible en [http://localhost:8080](http://localhost:8080).
Puedes consultar la documentación de Swagger en: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## 🧪 Pruebas

El proyecto incluye diferentes niveles de testing:

### Tests Unitarios e Integración
Utilizamos JUnit 5, Mockito y Testcontainers para asegurar el correcto funcionamiento.

```bash
./mvn test
```

### BDD (Behavior Driven Development)
Se utiliza **Cucumber** para definir escenarios de negocio en lenguaje Gherkin. Los archivos de características se encuentran en `src/test/resources/features`.

## 📌 Características Principales

*   Creación y consulta de Órdenes.
*   Manejo de estados de órden.
*   Publicación de eventos a Kafka cuando se crea o actualiza una órden.
*   Consumo de mensajes para actualizaciones de estado.
*   Manejo global de excepciones con códigos de error específicos.

---
Desarrollado para fines de aprendizaje y práctica técnica.
