# Investigación técnica: 001-ticket-buy-pom

**Feature**: Compra de Tickets TicketRush — POM + Page Factory
**Fecha**: 2026-03-20

---

## Decisión 1: Stack de automatización

| Componente | Decisión | Justificación |
|---|---|---|
| Lenguaje | Java 21 LTS (OpenJDK 21.0.10) | JDK instalado en el entorno; compatible con Serenity BDD 4.x |
| Build tool | Gradle 9.4.0 (Groovy DSL) | Versión instalada en el entorno |
| Framework BDD | Serenity BDD 4.x | Versión mínima compatible con Java 21 y Gradle 9.x |
| Runner | JUnit 5 Platform Suite + Cucumber Engine | Alineado con Java 21 y Serenity 4.x; JUnit 4 está en modo mantenimiento |
| Selenium Java 4.x | Declarado explícitamente en `build.gradle`; la versión debe coincidir con la transitiva de serenity-core para evitar conflictos — verificar en Maven antes de fijar |
| WebDriver Manager | WebDriverManager 5.x (bonigarcia) | Gestión automática de ChromeDriver sin dependencia de binario instalado |

**Alternativa descartada**: JUnit 4 (`CucumberWithSerenity`) — en modo mantenimiento
desde 2020; no apropiado para proyectos nuevos con Java 21 y Serenity 4.x.

---

## Decisión 2: Versiones de dependencias

Verificar en Maven Central al momento de implementar. Referencia de partida:

- `net.serenity-bdd:serenity-core` — versión 4.1.x o superior
- `net.serenity-bdd:serenity-cucumber` — misma versión que serenity-core
- `net.serenity-bdd.serenity-gradle-plugin` — misma versión que serenity-core
- `org.seleniumhq.selenium:selenium-java` — misma versión transitiva de serenity-core (declarar explícitamente por requerimiento de la constitución)
- `io.github.bonigarcia:webdrivermanager` — versión 5.8.x o superior
- `org.junit.platform:junit-platform-suite` — versión 1.10.x o superior
- `org.junit.jupiter:junit-jupiter` — versión 5.10.x o superior (mismo BOM que junit-platform-suite)

**Regla**: La versión del plugin Gradle DEBE coincidir con serenity-core para evitar incompatibilidades.

**Riesgo Gradle 9**: el `serenity-gradle-plugin` hasta la versión 4.1.x fue validado
contra Gradle 7/8. Gradle 9.4.0 (instalado en el entorno) introduce breaking changes
en la API de plugins de Gradle. Al inicializar el proyecto, verificar si existe una
versión del plugin declarada como compatible con Gradle 9 antes de fijar la versión.
Si no existe, evaluar usar el Gradle Wrapper con una versión 8.x como alternativa.

---

## Decisión 3: Diseño del POM — origen de los selectores

Los selectores de las Page Objects provienen del código fuente real del frontend
(`/home/jorge-ruiz/Documentos/Sofka/MVP TicketRush/ticketing_project_week0/frontend`),
no de suposiciones.

### Página /buy (BuyPage)

| Elemento | Selector confirmado | Fuente |
|---|---|---|
| Encabezado de página | `tagName = "h1"` → texto "Compra de Tickets" | `app/buy/page.tsx` línea h1 |
| Links de eventos con tickets disponibles | `xpath = "//a[contains(@href,'/buy/') and .//button[normalize-space()='Comprar tickets']]"` | `components/buyer-event-card.tsx` — Link a `/buy/{id}` con botón "Comprar tickets" |

### Página /buy/{id} (BuyDetailPage)

| Elemento | Selector confirmado | Fuente |
|---|---|---|
| Campo email | `id = "email"` | `app/buy/[id]/page.tsx` — `<Input id="email" type="email" placeholder="tu@email.com">` |
| Campo cantidad | `id = "quantity"` | `app/buy/[id]/page.tsx` |
| Botón de compra | `css = "button[type='submit']"` | `app/buy/[id]/page.tsx` — `<Button type="submit">` |
| Toast de error | `css = "[data-sonner-toast][data-type='error'] [data-title]"` | Estructura HTML de Sonner 1.7.4: `<li data-sonner-toast data-type="error"><div data-content><div data-title>texto</div>` |

**Mensaje de error exacto** al comprar con email vacío: `"El email es requerido"`
**Fuente**: `app/buy/[id]/page.tsx` línea `toast.error("El email es requerido")`, validación `if (!email.trim())`.

---

## Decisión 4: Independencia de escenarios — estrategia de datos

### Enfoque elegido: @BeforeAll Cucumber hook vía Java HttpClient

**Repositorio de la aplicación**:
`https://github.com/Jomruizgo/ticketing_project_week1.git`

**Backend**: ASP.NET Core 8.0, puerto `8002`
**Endpoints relevantes**:
- `GET /api/events` — listar eventos
- `POST /api/events` — crear evento (`name`, `startsAt`)
- `DELETE /api/events/{id}` — eliminar evento y sus tickets en cascada

**Implementación**: `TestSetupHooks.java` en el paquete `hooks/`, anotado con `@BeforeAll` de Cucumber.
Usa `java.net.http.HttpClient` (nativo desde Java 11 — sin dependencia adicional).

**Flujo idempotente** (se ejecuta automáticamente antes de cualquier escenario):
```
GET /api/events
  → buscar evento con name = "[TEST] TicketRush Automation Event"
  → si existe: DELETE /api/events/{id}
POST /api/events  { name: "[TEST] ...", startsAt: "2099-12-31T20:00:00Z" }
```

`startsAt` en 2099 garantiza que el evento nunca aparezca como finalizado.
El nombre con prefijo `[TEST]` lo identifica como dato de prueba y evita
colisión con datos reales.

**Por qué API y no contenedores desde cero**:
Los contenedores desde cero funcionan solo en local. Un ambiente de prueba
desplegado (staging, pre-producción) no puede reiniciarse entre ejecuciones.
La estrategia vía API funciona en cualquier ambiente donde el backend esté
accesible, lo que hace la suite portátil.

**Docker como conveniencia local únicamente**: si el ambiente no está levantado,
el `docker-compose.yml` del repositorio de la aplicación permite levantarlo.
Esto es infraestructura, no estrategia de datos.

**Edge case resuelto**: `DELETE /api/events/{id}` elimina tickets en cascada
(confirmado en el código del backend), por lo que no hay riesgo de fallo por
tickets en estado `paid` o `reserved`.

Ambos escenarios navegan de forma autónoma:
- **Escenario 1**: navega a `/buy` → selecciona primer evento disponible → verifica formulario.
- **Escenario 2**: navega a `/buy` → selecciona primer evento disponible → deja email vacío → intenta comprar → verifica error.

**Por qué no se usa un ID hardcodeado**: evita acoplamiento a datos concretos.
Navegar desde `/buy` y seleccionar el primer evento disponible es determinista
dado el estado conocido del seed.

**Por qué no se comparte estado entre escenarios**: Serenity abre una sesión de
WebDriver nueva por escenario. No existe estado compartido.

---

## Decisión 5: Estructura del toast — Sonner 1.7.4

Confirmado en `node_modules/sonner` del frontend. El elemento `<li>` con
`data-sonner-toast` tiene el atributo `data-type` con el tipo del toast
(`error`, `success`, etc.) y el texto del mensaje está en el hijo `[data-title]`.

Selector final para el mensaje de error: `[data-sonner-toast][data-type='error'] [data-title]`

**Alternativa descartada**: XPath por texto (`contains(text(), '...')`) — frágil ante
cambios de redacción; el selector por atributos es más robusto.
