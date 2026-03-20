# AUTO_FRONT_POM_FACTORY

Suite de automatización UI para el flujo de compra de tickets en **TicketRush**, implementada con el patrón **Page Object Model (POM) + Page Factory**.

## Stack tecnológico

- Java 21 LTS
- Gradle 9.4.0
- Serenity BDD 4.2.34
- Cucumber (Gherkin declarativo)
- JUnit 5 Platform Suite
- Selenium WebDriver 4.33.0
- WebDriverManager 5.9.3

## Estructura del proyecto

```text
src/test/
├── java/com/ticketrush/automation/
│   ├── hooks/
│   │   └── TestSetupHooks.java        # Seed idempotente de datos vía API
│   ├── pages/
│   │   ├── BuyPage.java               # POM para /buy
│   │   └── BuyDetailPage.java         # POM para /buy/{id}
│   ├── runners/
│   │   └── TestRunner.java            # JUnit 5 + Cucumber engine
│   └── stepdefinitions/
│       └── BuyTicketSteps.java        # Step definitions para ambos escenarios
└── resources/
    ├── features/
    │   └── buy_tickets.feature        # 2 escenarios: @positive y @negative
    └── serenity.conf                  # Configuración de Serenity BDD
```

## Prerrequisitos

1. **Java 21** instalado (`java -version`)
2. **Google Chrome** instalado (ChromeDriver se descarga automáticamente)
3. **Backend TicketRush** corriendo en `http://localhost:8002`
4. **Frontend TicketRush** corriendo en `http://localhost:3000`

Para levantar el entorno localmente, clonar el repositorio de la aplicación y ejecutar:

```bash
git clone https://github.com/Jomruizgo/ticketing_project_week1.git
cd ticketing_project_week1
docker compose up -d
```

## Ejecución

```bash
# Suite completa + reporte Serenity
./gradlew clean test aggregate

# Solo escenario positivo
./gradlew clean test aggregate -Dcucumber.filter.tags="@positive"

# Solo escenario negativo
./gradlew clean test aggregate -Dcucumber.filter.tags="@negative"
```

El seed de datos se ejecuta automáticamente antes de los escenarios — no requiere intervención manual.

## Reporte

El reporte HTML de Serenity se genera en:

```
target/site/serenity/index.html
```

## Escenarios

| Tag | Escenario | Descripción |
|-----|-----------|-------------|
| `@positive` | Buyer navigates to event detail | El comprador navega desde `/buy` al formulario de compra |
| `@negative` | Buyer cannot purchase without email | El sistema valida que el email es obligatorio |

## Flujo SDD (Specification-Driven Development)

Este proyecto fue desarrollado siguiendo un flujo de **desarrollo dirigido por especificación** mediante [Speckit](https://github.com/specify-dev/speckit). Cada fase del proceso genera artefactos de diseño que alimentan la siguiente, garantizando trazabilidad desde el requisito hasta el código.

### Fases del flujo

```text
Constitution → Specify → Plan → Tasks → Implement
```

1. **Constitution** — Se definieron los principios innegociables del proyecto (POM + Page Factory, Gherkin declarativo, independencia de escenarios, alcance acotado a 2 escenarios).
2. **Specify** — Se redactó la especificación funcional con historias de usuario, escenarios de aceptación y criterios de éxito medibles, sin detalles de implementación.
3. **Plan** — Se diseñó la arquitectura técnica: stack, estructura de archivos, decisiones de implementación y estrategia de datos.
4. **Tasks** — Se generó un plan de tareas ordenado por dependencias y fases, con checkpoints de validación entre cada fase.
5. **Implement** — Se ejecutaron las tareas fase por fase, verificando compilación y ejecución de tests en cada checkpoint.

### Artefactos de diseño

Todos los artefactos se encuentran en `specs/001-ticket-buy-pom/`:

| Artefacto | Archivo | Función |
|-----------|---------|---------|
| Especificación | [`spec.md`](specs/001-ticket-buy-pom/spec.md) | Historias de usuario, escenarios de aceptación y criterios de éxito. Define el **qué** sin detalles técnicos. |
| Plan técnico | [`plan.md`](specs/001-ticket-buy-pom/plan.md) | Arquitectura, stack tecnológico, estructura de archivos, diseño de Page Objects y estrategia de datos. Define el **cómo**. |
| Investigación | [`research.md`](specs/001-ticket-buy-pom/research.md) | Decisiones técnicas fundamentadas: origen de selectores CSS/XPath del frontend real, versiones de dependencias, estructura del toast Sonner. |
| Modelo de datos | [`data-model.md`](specs/001-ticket-buy-pom/data-model.md) | Diseño de las Page Objects (campos `@FindBy`, métodos de comportamiento) y datos de prueba. |
| Tareas | [`tasks.md`](specs/001-ticket-buy-pom/tasks.md) | Plan de ejecución con 14 tareas ordenadas por fases, dependencias entre tareas y oportunidades de paralelismo. |
| Guía de ejecución | [`quickstart.md`](specs/001-ticket-buy-pom/quickstart.md) | Instrucciones de ejecución, prerrequisitos y resolución de problemas frecuentes. |
| Checklist | [`checklists/requirements.md`](specs/001-ticket-buy-pom/checklists/requirements.md) | Validación de completitud y calidad de la especificación previo al planning. |

### Constitución del proyecto

La constitución (`.specify/memory/constitution.md`) establece 5 principios que gobiernan todo el desarrollo:

| # | Principio | Descripción |
|---|-----------|-------------|
| I | POM + Page Factory | Toda interacción con el navegador encapsulada en Page Objects con `@FindBy` |
| II | Gherkin Declarativo | Feature files sin IDs, selectores ni detalles técnicos |
| III | Independencia de Escenarios | Cada escenario navega desde cero; sin estado compartido |
| IV | Alcance Acotado | Exactamente 1 feature file, 2 escenarios, 0 componentes Screenplay |
| V | Simplicidad y Nombres Semánticos | Sin paquetes `utils` ni `constants` injustificados |
