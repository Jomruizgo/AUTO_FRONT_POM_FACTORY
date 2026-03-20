# Especificación de Feature: Compra de Tickets TicketRush — POM + Page Factory

**Feature Branch**: `001-ticket-buy-pom`
**Creada**: 2026-03-20
**Estado**: Draft
**Alcance**: exactamente 2 escenarios — 1 flujo positivo, 1 flujo negativo

---

## Historias de Usuario y Escenarios

### HU-POM-01 — Navegar al detalle de un evento disponible (Prioridad: P1)

Como comprador,
quiero ingresar a la página de compra y abrir el detalle de un evento disponible,
para iniciar la compra de tickets.

**Por qué esta prioridad**: Es el punto de entrada obligatorio del flujo de compra.
Sin este paso no es posible llegar al formulario de compra.

**Prueba independiente**: Ejecutable de forma aislada navegando a `/buy`, verificando
que se muestre al menos una card de evento con el botón "Comprar tickets" activo, y
confirmando que al pulsarlo el sistema navega a `/buy/{id}` y presenta el formulario
de compra con el campo "Tu email" visible.

**Escenarios de aceptación**:

1. **Dado** que el sistema tiene al menos un evento disponible con tickets,
   **Cuando** el comprador accede a la página de compra,
   **Entonces** se muestran las cards de los eventos disponibles con la opción
   de compra activa.

2. **Dado** que el comprador visualiza un evento disponible en la página de compra,
   **Cuando** selecciona ese evento pulsando "Comprar tickets",
   **Entonces** el sistema navega al detalle del evento y el formulario de compra
   es visible con el campo "Tu email" y el botón de compra.

---

### HU-POM-02 — Validación de email requerido al intentar comprar (Prioridad: P2)

Como comprador,
quiero intentar comprar un ticket sin ingresar correo,
para comprobar que el sistema exige ese dato obligatorio.

**Por qué esta prioridad**: Cubre la validación de negocio más básica del formulario.
Es independiente del flujo positivo porque no requiere completar la reserva.

**Prueba independiente**: Ejecutable de forma aislada navegando directamente a
`/buy/{id}` de un evento válido, dejando vacío el campo email, pulsando el botón
de compra y verificando que aparece el mensaje de error sin avanzar al paso de
procesamiento.

**Escenario de aceptación**:

1. **Dado** que el comprador está en el formulario de compra de un evento válido,
   **Cuando** deja vacío el campo "Tu email" e intenta comprar,
   **Entonces** el sistema muestra el mensaje "El email es requerido"
   sin avanzar al paso de procesamiento.

---

### Casos límite

- Si no hay eventos disponibles en `/buy`, el sistema muestra el mensaje
  "No hay eventos disponibles". Este estado no es parte de los 2 escenarios definidos
  pero la Page Object debe tolerarlo sin lanzar excepción.
- Eventos con estado "Evento finalizado" o "Sin tickets disponibles" muestran el
  botón correspondiente deshabilitado; tampoco son parte del alcance definido.
- Acceder a un `id` inexistente en `/buy/{id}` está fuera del alcance de este
  repositorio.

---

## Requisitos Funcionales

- **RF-001**: El sistema DEBE mostrar en la página de compra las cards de eventos
  disponibles, incluyendo el nombre del evento y el botón "Comprar tickets" activo.
- **RF-002**: El sistema DEBE navegar al detalle del evento al pulsar "Comprar tickets"
  en la card de un evento con tickets disponibles.
- **RF-003**: La página de detalle DEBE mostrar un formulario con el campo "Tu email"
  (atributo HTML `id="email"`, placeholder `tu@email.com`) y un botón de compra.
- **RF-004**: El sistema DEBE mostrar el mensaje "El email es requerido" cuando el
  comprador intenta comprar con el campo email vacío.
- **RF-005**: El formulario NO DEBE avanzar al estado "Procesando tu compra..." si el
  campo email está vacío.

### Entidades clave

- **Evento**: entidad con nombre, fecha y cantidad de tickets disponibles. Se obtiene
  del backend y se renderiza como card en la página de compra. Tiene un identificador
  único usado en la URL del detalle.
- **Formulario de compra**: contiene campo `email` (obligatorio, validado en cliente),
  campo de cantidad de tickets y campo de tiempo de expiración de la reserva.

---

## Criterios de Éxito

- **CE-001**: El comprador puede ver las cards de eventos disponibles al acceder a la
  página de compra.
- **CE-002**: Al seleccionar un evento disponible, el comprador llega al formulario de
  compra con el campo de email visible.
- **CE-003**: Al intentar comprar sin email, el mensaje "El email es requerido" aparece
  de forma inmediata, sin recarga de página ni avance al paso de procesamiento.
- **CE-004**: Ambos escenarios se ejecutan y pasan de forma independiente, sin
  depender del estado dejado por el otro.

---

## Supuestos y Restricciones

- El frontend está disponible en `http://localhost:3000` durante la ejecución de
  los escenarios.
- Existe al menos un evento con tickets disponibles en el sistema al iniciar la suite.
- Los selectores usados en las Page Objects se basan en atributos HTML observados
  en el código fuente real: `id="email"`, texto de botón "Comprar tickets", encabezado
  "Compra de Tickets". No se usan selectores inventados.
- El flujo de pago con tarjeta (formulario PaymentForm) está fuera del alcance.
- El patrón Screenplay está explícitamente excluido de este repositorio.
- No se agregan escenarios adicionales sin enmienda a la constitución del proyecto.
