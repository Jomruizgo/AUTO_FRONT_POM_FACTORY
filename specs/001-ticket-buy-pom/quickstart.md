# Guía de ejecución: AUTO_FRONT_POM_FACTORY

## Prerrequisitos

1. **Java 21 LTS** instalado (`java -version` debe mostrar 21.x).
2. **Google Chrome** instalado (WebDriverManager descarga ChromeDriver automáticamente).
3. **Gradle 9** disponible en el PATH (`gradle --version`).
4. **Backend TicketRush accesible** en `http://localhost:8002` (o el host del ambiente objetivo).
5. **Frontend TicketRush accesible** en `http://localhost:3000`.

> Para levantar el ambiente localmente, clonar el repositorio de la aplicación:
> `https://github.com/Jomruizgo/ticketing_project_week1.git`
> y ejecutar `docker compose up -d` desde su raíz.

---

## Flujo principal

```bash
# Ejecutar la suite y generar el reporte (el seed de datos es automático)
./gradlew clean test aggregate
```

`TestSetupHooks.java` ejecuta el seed automáticamente antes de los escenarios:
1. Busca el evento de prueba `[TEST] TicketRush Automation Event` vía `GET /api/events`.
2. Si existe, lo elimina con `DELETE /api/events/{id}` (cascada elimina sus tickets).
3. Crea un evento fresco con `POST /api/events` y `startsAt` en 2099.

El reporte HTML de Serenity queda en `target/site/serenity/index.html`.

---

## Ejecutar un escenario por tag

```bash
# Solo el escenario positivo
./gradlew clean test aggregate -Dcucumber.filter.tags="@positive"

# Solo el escenario negativo
./gradlew clean test aggregate -Dcucumber.filter.tags="@negative"
```

> El seed se ejecuta automáticamente. El entorno (backend + frontend) debe estar disponible.

---

## Verificar que el reporte se generó

```bash
ls target/site/serenity/index.html
```

Abrir en el navegador:

```bash
xdg-open target/site/serenity/index.html   # Linux
open target/site/serenity/index.html        # macOS
```

---

## Resolución de problemas frecuentes

| Problema | Causa probable | Solución |
|---|---|---|
| `Connection refused: localhost:8002` | Backend no disponible | Verificar que el backend está corriendo; levantar con `docker compose up -d` si es local |
| `Connection refused: localhost:3000` | Frontend no disponible | Levantar el frontend con `npm run dev` o vía Docker |
| `No events available` | Backend no accesible durante el seed | Verificar que el backend responde en `http://localhost:8002`; el seed lo ejecuta `TestSetupHooks.java` automáticamente al inicio |
| `ChromeDriver error` | Chrome desactualizado | Actualizar Chrome; WebDriverManager se adapta automáticamente |
| Tests pasan pero no hay reporte | Tarea `aggregate` no ejecutada | Usar siempre `./gradlew clean test aggregate` juntos |
