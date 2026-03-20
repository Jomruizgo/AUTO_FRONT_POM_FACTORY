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

**Precondición del entorno**: el backend debe tener al menos un evento con tickets
disponibles antes de ejecutar la suite. Esta precondición es responsabilidad del
entorno de pruebas, no de la automatización.
