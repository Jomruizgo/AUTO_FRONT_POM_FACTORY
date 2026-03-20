---
description: "Task list for 001-ticket-buy-pom — TicketRush UI Automation (POM + Page Factory)"
---

# Tareas: Compra de Tickets TicketRush — POM + Page Factory

**Input**: `specs/001-ticket-buy-pom/plan.md`, `specs/001-ticket-buy-pom/spec.md`
**Stack**: Java 21 · Gradle 9.4.0 · Serenity BDD 4.x · Cucumber · JUnit 5 Platform Suite · Selenium WebDriver · WebDriverManager

---

## Formato: `[ID] [P?] [Story?] Descripción`

- **[P]**: ejecutable en paralelo (archivos distintos, sin dependencias pendientes)
- **[Story]**: historia de usuario a la que pertenece la tarea (US1, US2)

---

## Phase 1: Setup

**Propósito**: inicializar la estructura base del proyecto Gradle.

- [ ] T001 Crear `build.gradle` y `settings.gradle` en la raíz del repositorio con la configuración de plugins y el nombre del proyecto
- [ ] T002 Crear la estructura de directorios `src/test/java/com/ticketrush/automation/pages/`, `stepdefinitions/`, `runners/`, `hooks/` y `src/test/resources/features/`

---

## Phase 2: Foundational (prerrequisitos bloqueantes)

**Propósito**: infraestructura compartida que ambas historias de usuario necesitan antes de poder implementarse.

**⚠️ CRÍTICO**: ninguna historia puede comenzar hasta completar esta fase.

- [ ] T003 Configurar dependencias de prueba en `build.gradle`: Serenity BDD 4.x, `serenity-cucumber`, `selenium-java` (versión transitiva de serenity-core, declarada explícitamente), `junit-platform-suite`, `junit-jupiter`, WebDriverManager 5.x; activar `useJUnitPlatform()` y `java toolchain` para Java 21
- [ ] T004 [P] Crear `src/test/resources/serenity.conf` con `webdriver.driver=chrome`, `serenity.project.name`, `take.screenshots=FOR_FAILURES` y `pages.default.base.url=http://localhost:3000`
- [ ] T005 [P] Crear `src/test/resources/features/buy_tickets.feature` con los dos escenarios declarativos completos (`@positive` y `@negative`) tal como están definidos en el plan
- [ ] T006 [P] Crear `src/test/java/com/ticketrush/automation/runners/TestRunner.java` con `@Suite`, `@IncludeEngines("cucumber")`, `@SelectClasspathResource("features")` y los `@ConfigurationParameter` de plugin y glue
- [ ] T007 [P] Crear `src/test/java/com/ticketrush/automation/pages/BuyPage.java` extendiendo `PageObject` con todos los `@FindBy` y métodos definidos en `data-model.md`: `pageHeader`, `availableEventLinks`, `open()`, `hasAvailableEvents()`, `selectFirstAvailableEvent()`
- [ ] T008 [P] Crear `src/test/java/com/ticketrush/automation/pages/BuyDetailPage.java` extendiendo `PageObject` con todos los `@FindBy` y métodos definidos en `data-model.md`: `emailField`, `purchaseButton`, `errorToast`, `isPurchaseFormVisible()`, `clearEmail()`, `attemptPurchase()`, `getErrorMessage()`
- [ ] T009 [P] Crear `src/test/java/com/ticketrush/automation/hooks/TestSetupHooks.java` con `@BeforeAll` que ejecuta el seed idempotente vía `java.net.http.HttpClient`: `GET /api/events` para buscar `[TEST] TicketRush Automation Event`, `DELETE /api/events/{id}` si existe, y `POST /api/events` con `startsAt` en 2099

**Checkpoint**: la estructura compila (`./gradlew compileTestJava`) sin errores antes de continuar.

---

## Phase 3: HU-POM-01 — Buyer navigates to event detail (Prioridad: P1) 🎯 MVP

**Objetivo**: el comprador puede navegar desde `/buy` al formulario de compra de un evento disponible.

**Prueba independiente**: `./gradlew clean test aggregate -Dcucumber.filter.tags="@positive"`

- [ ] T010 [US1] Crear `src/test/java/com/ticketrush/automation/stepdefinitions/BuyTicketSteps.java` con el `@Before setUp()` que obtiene el WebDriver gestionado por Serenity e inicializa `BuyPage` y `BuyDetailPage`, más los tres pasos de US1: `@Given("the buyer is on the ticket purchase page")`, `@When("the buyer selects an available event")`, `@Then("the purchase form is displayed")`

**Checkpoint**: el escenario `@positive` pasa de forma aislada antes de continuar con US2.

---

## Phase 4: HU-POM-02 — Buyer cannot purchase without email (Prioridad: P2)

**Objetivo**: el sistema valida que el email es obligatorio al intentar comprar.

**Prueba independiente**: `./gradlew clean test aggregate -Dcucumber.filter.tags="@negative"`

- [ ] T011 [US2] Agregar los tres pasos de US2 a `BuyTicketSteps.java`: `@Given("the buyer is on the purchase form of an available event")`, `@When("the buyer attempts to purchase without entering an email")`, `@Then("the system notifies that the email is required")` con aserción sobre `getErrorMessage()` igual a `"El email es requerido"`

**Checkpoint**: el escenario `@negative` pasa de forma aislada antes de continuar.

---

## Phase 5: Polish y verificación final

**Propósito**: confirmar que la suite completa cumple los criterios de finalización del plan.

- [ ] T012 [P] Verificar que `@positive` pasa en aislamiento: `./gradlew clean test aggregate -Dcucumber.filter.tags="@positive"`
- [ ] T013 [P] Verificar que `@negative` pasa en aislamiento: `./gradlew clean test aggregate -Dcucumber.filter.tags="@negative"`
- [ ] T014 Ejecutar la suite completa y verificar que el reporte Serenity se genera en `target/site/serenity/index.html`: `./gradlew clean test aggregate`

---

## Dependencias y orden de ejecución

### Dependencias entre fases

- **Phase 1** (Setup): sin dependencias — puede comenzar de inmediato
- **Phase 2** (Foundational): depende de Phase 1 — **bloquea** ambas historias
- **Phase 3** (US1): depende de Phase 2 — no depende de US2
- **Phase 4** (US2): depende de Phase 2 y de T010 (BuyTicketSteps.java ya creado)
- **Phase 5** (Polish): depende de Phase 3 y Phase 4

### Dependencias entre tareas

- T003 depende de T001 y T002 (estructura de directorios creada)
- T004–T009 pueden ejecutarse en paralelo entre sí una vez T002 esté completo
- T010 depende de T007 y T008 (Page Objects creados)
- T011 depende de T010 (BuyTicketSteps.java creado)
- T012 y T013 dependen de T011 y pueden ejecutarse en paralelo
- T014 depende de T012 y T013

### Oportunidades de paralelismo

```bash
# Phase 2 — todos estos archivos son independientes entre sí:
T004: serenity.conf
T005: buy_tickets.feature
T006: TestRunner.java
T007: BuyPage.java
T008: BuyDetailPage.java
T009: TestSetupHooks.java

# Phase 5 — ejecuciones independientes por tag:
T012: @positive en aislamiento
T013: @negative en aislamiento
```

---

## Estrategia de implementación

### MVP — solo US1 (Phase 1 + 2 + 3)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational — verificar compilación
3. Completar Phase 3: US1 — verificar `@positive` en aislamiento
4. **PARAR Y VALIDAR**: el comprador llega al formulario de compra ✅
5. Continuar con US2 solo si US1 pasa limpio

### Entrega incremental

1. Phase 1 + 2 → compilación verde
2. Phase 3 (US1) → escenario `@positive` pasa → MVP funcional
3. Phase 4 (US2) → escenario `@negative` pasa → suite completa
4. Phase 5 → reporte Serenity generado → entrega final

---

## Notas

- `[P]` = archivos distintos, sin dependencias — pueden ejecutarse en paralelo
- `[USx]` = tarea mapeada a historia de usuario específica
- El seed de datos se ejecuta automáticamente vía `TestSetupHooks.java @BeforeAll` — no requiere paso manual
- El reporte se genera **solo** con la tarea `aggregate`; nunca omitirla del comando
- No añadir escenarios, Page Objects ni step definitions más allá de los definidos aquí — la constitución v1.0.0 lo prohíbe
