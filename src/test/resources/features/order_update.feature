# language: es
Característica: Sincronización de estados de órdenes vía eventos
  Como dominio de gestión de órdenes
  Quiero procesar los eventos de actualización de estado que llegan por mensajería
  Para que mi base de datos refleje la realidad del proceso de envío

  Escenario: El sistema actualiza una orden al recibir el evento de envío
    Dado que existe una orden guardada con el ID "ord-777" y estado "active"
    Cuando el sistema recibe un evento en Kafka para la orden "ord-777" con el nuevo estado "shipped"
    Entonces la orden "ord-777" debe actualizarse en la base de datos al estado "shipped"