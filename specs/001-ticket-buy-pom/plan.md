# Plan de implementación: Compra de Tickets TicketRush — POM + Page Factory

**Branch**: `001-ticket-buy-pom` | **Fecha**: 2026-03-20 | **Spec**: [spec.md](spec.md)
**Input**: `specs/001-ticket-buy-pom/spec.md`

---

## Resumen

Implementar un proyecto de automatización UI con Serenity BDD + Cucumber que cubra
exactamente 2 escenarios independientes sobre el frontend TicketRush:
uno positivo (navegar al formulario de compra) y uno negativo (validación de email
requerido). El diseño de las Page Objects se deriva del código fuente real del frontend
y de la UI observable en ejecución.

---

## Contexto técnico

**Lenguaje/Versión**: Java 21 LTS (OpenJDK 21.0.10)
**Dependencias principales**: Serenity BDD 4.x, Selenium WebDriver 4.x (declarado explícitamente), WebDriverManager 5.x, JUnit 5 (Jupiter + Platform Suite)
**Almacenamiento**: N/A
**Testing**: `./gradlew clean test aggregate` — Serenity report en `target/site/serenity/`
**Plataforma objetivo**: Desktop browser Chrome, Linux
**Tipo de proyecto**: suite de automatización UI
**Restricciones**: exactamente 2 escenarios, sin Screenplay, frontend en `http://localhost:3000`

---

## Constitution Check

*Gate evaluado antes de iniciar implementación.*

| Principio | Estado | Evidencia |
|---|---|---|
| I. POM + Page Factory | ✅ | BuyPage y BuyDetailPage extienden `PageObject`; todos los elementos declarados con `@FindBy`; step definitions sin llamadas directas a WebDriver |
| II. Gherkin Declarativo | ✅ | Feature file sin IDs, selectores ni detalles técnicos; pasos en lenguaje de negocio |
| III. Independencia de Escenarios | ✅ | Cada escenario navega desde cero; Serenity abre sesión WebDriver nueva por escenario |
| IV. Alcance Acotado | ✅ | Exactamente 1 feature file, 2 escenarios, 0 componentes Screenplay |
| V. Simplicidad y Nombres Semánticos | ✅ | `hooks/` justificado por lógica HTTP no trivial (seed); sin `utils` ni `constants`; nombres semánticos en todas las clases |

Sin violaciones — no se requiere sección de Complexity Tracking.

---

## Estructura del proyecto

### Documentación (esta feature)

```text
specs/001-ticket-buy-pom/
├── plan.md           ← este archivo
├── research.md       ← decisiones técnicas y origen de selectores
├── data-model.md     ← diseño de Page Objects y datos de prueba
├── quickstart.md     ← instrucciones de ejecución
└── checklists/
    └── requirements.md
```

### Código fuente (raíz del repositorio)

*Decisión técnica*: estructura estándar de proyecto Serenity BDD con Gradle.
No viene prescrita por el enunciado; se adopta la convención reconocida del ecosistema.

```text
build.gradle
settings.gradle
src/
└── test/
    ├── java/
    │   └── com/ticketrush/automation/
    │       ├── hooks/
    │       │   └── TestSetupHooks.java
    │       ├── pages/
    │       │   ├── BuyPage.java
    │       │   └── BuyDetailPage.java
    │       ├── stepdefinitions/
    │       │   └── BuyTicketSteps.java
    │       └── runners/
    │           └── TestRunner.java
    └── resources/
        ├── features/
        │   └── buy_tickets.feature
        └── serenity.conf
```

Paquete `hooks` justificado: `TestSetupHooks.java` contiene lógica no trivial de gestión de datos vía HTTP (GET → DELETE → POST). Sin él la suite no es autónoma. `utils` y `constants` siguen sin justificación.

---

## Decisiones de implementación

### build.gradle

```groovy
plugins {
    id 'java'
    id 'net.serenity-bdd.serenity-gradle-plugin' version '4.1.x'
}

group = 'com.ticketrush'
version = '1.0.0'

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation 'net.serenity-bdd:serenity-core:4.1.x'
    testImplementation 'net.serenity-bdd:serenity-cucumber:4.1.x'
    testImplementation 'org.seleniumhq.selenium:selenium-java:4.x.x'
    testImplementation 'io.github.bonigarcia:webdrivermanager:5.8.x'
    testImplementation 'org.junit.platform:junit-platform-suite:1.10.x'
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.x'
}

test {
    useJUnitPlatform()
    ignoreFailures = true
    systemProperty "cucumber.filter.tags", System.getProperty("cucumber.filter.tags", "")
}
```

> **Notas de compatibilidad con Gradle 9.4.0** (versión instalada en el entorno):
>
> - `gradle.startParameter.continueOnFailure = true` fue **eliminado en Gradle 9**.
>   Se reemplaza con `test { ignoreFailures = true }`.
> - `sourceCompatibility` / `targetCompatibility` se reemplazan con `java { toolchain {} }`
>   para que Gradle 9 gestione el JDK correcto automáticamente.
> - **Riesgo a verificar**: el `serenity-gradle-plugin` 4.1.x fue diseñado para
>   Gradle 7/8. Gradle 9 introdujo breaking changes en la API de plugins. Al crear
>   el proyecto, verificar que existe una versión del plugin compatible con Gradle 9
>   en el [repositorio de Serenity](https://github.com/serenity-bdd/serenity-gradle-plugin)
>   antes de fijar la versión.
>
> Reemplazar los marcadores `x` con la última versión estable disponible en Maven Central.
> Selenium debe declararse con la misma versión que serenity-core gestiona internamente
> para evitar conflictos; verificar la versión transitiva antes de fijar.
> La versión del plugin Gradle DEBE coincidir con `serenity-core`.
> Las versiones de `junit-platform-suite` y `junit-jupiter` DEBEN ser coherentes
> (mismo BOM de JUnit 5).

### settings.gradle

```groovy
rootProject.name = 'auto-front-pom-factory'
```

### serenity.conf

```conf
webdriver {
  driver = chrome
}

serenity {
  project.name = "TicketRush UI Automation"
  take.screenshots = FOR_FAILURES
}

pages {
  default.base.url = "http://localhost:3000"
}
```

### TestRunner.java

*Decisión técnica*: JUnit 5 Platform Suite + Cucumber Engine — integración moderna
y alineada con Java 21. Evita el runner `@RunWith` de JUnit 4, que está en modo
mantenimiento.

```java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(
    key   = PLUGIN_PROPERTY_NAME,
    value = "io.cucumber.core.plugin.SerenityReporterParallel"
)
@ConfigurationParameter(
    key   = GLUE_PROPERTY_NAME,
    value = "com.ticketrush.automation"
)
public class TestRunner {}
```

### buy_tickets.feature

Gherkin declarativo: sin IDs, sin selectores, sin tiempos de espera.
Los tags `@positive` / `@negative` permiten ejecución aislada por escenario.

```gherkin
Feature: Ticket purchase on TicketRush

  @positive
  Scenario: Buyer navigates to event detail from purchase list
    Given the buyer is on the ticket purchase page
    When the buyer selects an available event
    Then the purchase form is displayed

  @negative
  Scenario: Buyer cannot purchase a ticket without providing an email
    Given the buyer is on the purchase form of an available event
    When the buyer attempts to purchase without entering an email
    Then the system notifies that the email is required
```

### TestSetupHooks.java

Gestión autónoma de datos de prueba. El `@BeforeAll` se ejecuta una vez antes de
todos los escenarios. Usa `java.net.http.HttpClient` (Java 11+, sin dependencia extra).

```java
public class TestSetupHooks {

    private static final String API_BASE    = "http://localhost:8002/api";
    private static final String EVENT_NAME  = "[TEST] TicketRush Automation Event";
    private static final String STARTS_AT   = "2099-12-31T20:00:00Z";

    @BeforeAll
    public static void seedTestEvent() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        deleteExistingTestEvent(client);
        createTestEvent(client);
    }

    private static void deleteExistingTestEvent(HttpClient client) throws Exception {
        // GET /api/events → find EVENT_NAME → DELETE /api/events/{id}
    }

    private static void createTestEvent(HttpClient client) throws Exception {
        // POST /api/events { name: EVENT_NAME, startsAt: STARTS_AT }
    }
}
```

> Los cuerpos de los métodos privados se implementan en la fase de codificación.
> El esqueleto define la responsabilidad y las dependencias de cada método.

### BuyPage.java — origen del diseño

Derivado de `app/buy/page.tsx` y `components/buyer-event-card.tsx` del frontend real.

```java
public class BuyPage extends PageObject {

    @FindBy(tagName = "h1")
    private WebElement pageHeader;

    @FindBy(xpath = "//a[contains(@href,'/buy/')"
                  + " and .//button[normalize-space()='Comprar tickets']]")
    private List<WebElement> availableEventLinks;

    public BuyPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        openAt("/buy");
    }

    public boolean hasAvailableEvents() {
        return !availableEventLinks.isEmpty();
    }

    public void selectFirstAvailableEvent() {
        availableEventLinks.get(0).click();
    }
}
```

### BuyDetailPage.java — origen del diseño

Derivado de `app/buy/[id]/page.tsx` del frontend real.
- `id="email"` confirmado en el código fuente.
- Selector del toast confirmado en la estructura HTML de Sonner 1.7.4.

```java
public class BuyDetailPage extends PageObject {

    @FindBy(id = "email")
    private WebElement emailField;

    @FindBy(css = "button[type='submit']")
    private WebElement purchaseButton;

    @FindBy(css = "[data-sonner-toast][data-type='error'] [data-title]")
    private WebElement errorToast;

    public BuyDetailPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPurchaseFormVisible() {
        return emailField.isDisplayed();
    }

    public void clearEmail() {
        emailField.clear();
    }

    public void attemptPurchase() {
        purchaseButton.click();
    }

    public String getErrorMessage() {
        waitFor(errorToast).waitUntilVisible();
        return errorToast.getText();
    }
}
```

### BuyTicketSteps.java

Una sola clase de step definitions para ambos escenarios (no hay duplicación que
justifique dividirla). WebDriver gestionado por Serenity; sin `driver.quit()` manual.

```java
public class BuyTicketSteps {

    private BuyPage buyPage;
    private BuyDetailPage buyDetailPage;

    @Before
    public void setUp() {
        WebDriver driver = Serenity.getWebdriverManager().getWebdriver();
        buyPage = new BuyPage(driver);
        buyDetailPage = new BuyDetailPage(driver);
    }

    @Given("the buyer is on the ticket purchase page")
    public void buyerIsOnTicketPurchasePage() {
        buyPage.open();
    }

    @When("the buyer selects an available event")
    public void buyerSelectsAvailableEvent() {
        buyPage.selectFirstAvailableEvent();
    }

    @Then("the purchase form is displayed")
    public void purchaseFormIsDisplayed() {
        assertThat(buyDetailPage.isPurchaseFormVisible()).isTrue();
    }

    @Given("the buyer is on the purchase form of an available event")
    public void buyerIsOnPurchaseForm() {
        buyPage.open();
        buyPage.selectFirstAvailableEvent();
    }

    @When("the buyer attempts to purchase without entering an email")
    public void buyerAttemptsPurchaseWithoutEmail() {
        buyDetailPage.clearEmail();
        buyDetailPage.attemptPurchase();
    }

    @Then("the system notifies that the email is required")
    public void systemNotifiesEmailRequired() {
        assertThat(buyDetailPage.getErrorMessage())
            .isEqualTo("El email es requerido");
    }
}
```

---

## Estrategia de independencia de escenarios

| Aspecto | Estrategia |
|---|---|
| WebDriver | Serenity crea una sesión nueva por escenario automáticamente |
| Datos | `@BeforeAll` en `TestSetupHooks.java` — seed idempotente automático, sin paso manual |
| Nombre del evento de prueba | `[TEST] TicketRush Automation Event` — identificable, no colisiona con datos reales |
| `startsAt` del evento | 2099-12-31 — nunca aparece como evento finalizado |
| ID de evento | Obtenido dinámicamente desde `/buy` — no hardcodeado |

### Gestión del entorno — estrategia de datos vía API

La estrategia de datos usa el API REST del backend directamente, lo que la hace
independiente del entorno (local, staging, pre-producción). No depende de Docker
ni de cómo está desplegado el backend.

**Flujo idempotente** (ejecutar antes de `./gradlew test`):
```
GET /api/events → buscar "[TEST] TicketRush Automation Event"
  → si existe: DELETE /api/events/{id}
  → POST /api/events con nombre y startsAt en 2099
```

`startsAt` en 2099 garantiza que el evento nunca aparezca como "finalizado"
independientemente de cuándo se ejecute la suite.

El nombre `[TEST] TicketRush Automation Event` identifica el dato como test data,
evita colisión con datos reales y permite que el script lo encuentre y elimine sin
ambigüedad.

Este flujo se implementa en `TestSetupHooks.java` como `@BeforeAll` de Cucumber,
usando `java.net.http.HttpClient` (nativo desde Java 11, sin dependencia adicional).
La suite es completamente autónoma: `./gradlew clean test aggregate` hace todo.

**Docker como conveniencia local** (no como estrategia de datos):
Si el entorno no está levantado, el repositorio de la aplicación
(`https://github.com/Jomruizgo/ticketing_project_week1.git`) provee un
`docker-compose.yml` para levantarlo. Esto es un paso previo de infraestructura,
no parte de la estrategia de datos de la suite.

---

## Criterio de finalización

El proyecto está completo cuando:
1. `./gradlew clean test` ejecuta los 2 escenarios sin error de compilación ni fallo de runner.
2. `./gradlew aggregate` genera el reporte en `target/site/serenity/index.html`.
3. Ambos escenarios pasan de forma aislada con `-Dcucumber.filter.tags="@positive"` y `@negative`.
4. Las 6 puertas de calidad de la constitución están satisfechas.
