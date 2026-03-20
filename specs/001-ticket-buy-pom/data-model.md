# Modelo de datos: 001-ticket-buy-pom

**Nota**: Este es un proyecto de automatización UI, no una aplicación de datos.
El "modelo" describe el diseño de las Page Objects y los datos de prueba,
derivados de la UI real del SUT.

---

## Page Objects

### BuyPage — `/buy`

**Propósito**: encapsula toda interacción con la página de listado de eventos.

| Campo (`@FindBy`) | Selector | Tipo | Elemento UI |
|---|---|---|---|
| `pageHeader` | `tagName = "h1"` | `WebElement` | Encabezado "Compra de Tickets" |
| `availableEventLinks` | `xpath = "//a[contains(@href,'/buy/') and .//button[normalize-space()='Comprar tickets']]"` | `List<WebElement>` | Links de eventos con tickets disponibles |

**Métodos de comportamiento**:

| Método | Descripción |
|---|---|
| `open()` | Navega a la URL base del SUT (gestiona Serenity PageObject) |
| `selectFirstAvailableEvent()` | Hace click en `availableEventLinks.get(0)` |
| `hasAvailableEvents()` | Retorna `!availableEventLinks.isEmpty()` |

---

### BuyDetailPage — `/buy/{id}`

**Propósito**: encapsula toda interacción con el formulario de compra de un evento.

| Campo (`@FindBy`) | Selector | Tipo | Elemento UI |
|---|---|---|---|
| `emailField` | `id = "email"` | `WebElement` | Campo "Tu email" (type email) |
| `purchaseButton` | `css = "button[type='submit']"` | `WebElement` | Botón "Comprar N Ticket/s" |
| `errorToast` | `css = "[data-sonner-toast][data-type='error'] [data-title]"` | `WebElement` | Mensaje de error Sonner |

**Métodos de comportamiento**:

| Método | Descripción |
|---|---|
| `isPurchaseFormVisible()` | Retorna `emailField.isDisplayed()` |
| `clearEmail()` | Limpia el campo email (`emailField.clear()`) |
| `attemptPurchase()` | Hace click en `purchaseButton` |
| `getErrorMessage()` | Retorna `errorToast.getText()` (con espera implícita de Serenity) |

---

## Datos de prueba

| Dato | Valor | Origen |
|---|---|---|
| URL base del SUT | `http://localhost:3000` | Configurado en `serenity.conf` |
| Email vacío (escenario negativo) | `""` (cadena vacía — no se ingresa nada) | Condición del escenario |
| Evento de prueba | Primer evento con botón "Comprar tickets" activo | Obtenido dinámicamente desde `/buy` |

**Precondición del entorno**: gestionada automáticamente por `TestSetupHooks.java`
mediante `@BeforeAll`. No requiere intervención manual.

---

## TestSetupHooks

**Propósito**: seed idempotente de datos de prueba vía API REST antes de cualquier escenario.

| Constante | Valor |
|---|---|
| `API_BASE` | `http://localhost:8002/api` |
| `EVENT_NAME` | `[TEST] TicketRush Automation Event` |
| `STARTS_AT` | `2099-12-31T20:00:00Z` |

**Flujo** (`@BeforeAll`):
1. `GET /api/events` → buscar evento con `name = EVENT_NAME`
2. Si existe → `DELETE /api/events/{id}`
3. `POST /api/events` con `name` y `startsAt`

**Nota**: usa `java.net.http.HttpClient` (nativo desde Java 11 — sin dependencia adicional).
