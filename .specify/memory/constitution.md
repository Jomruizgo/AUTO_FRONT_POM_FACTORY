<!--
INFORME DE SINCRONIZACIÓN
==========================
Cambio de versión: [plantilla sin versión] → 1.0.0
Principios modificados: N/A (primera ratificación)
Secciones añadidas:
  - Principios Fundamentales (I–V)
  - Stack Tecnológico
  - Puertas de Calidad
  - Gobernanza
Secciones eliminadas: N/A
Plantillas que requieren actualización:
  - .specify/templates/plan-template.md ✅ compatible (sin cambios necesarios; sección "Constitution Check" ya presente)
  - .specify/templates/spec-template.md ✅ compatible (restricción de alcance cubierta por el Principio IV)
  - .specify/templates/tasks-template.md ✅ compatible (límite de 2 escenarios aplicado por el Principio IV)
TODOs pendientes: ninguno — todos los campos resueltos en la ratificación.
-->

# Constitución — TicketRush UI Automation

## Principios Fundamentales

### I. POM + Page Factory (INNEGOCIABLE)

Toda interacción con el navegador DEBE encapsularse en una clase Page Object.
Los campos de la Page Object DEBEN declararse con anotaciones `@FindBy` e inicializarse
mediante `PageFactory.initElements`. Las definiciones de pasos y el código glue de
Cucumber NO DEBEN contener llamadas directas a WebDriver ni búsquedas de elementos sin
pasar por la Page Object.

**Justificación**: Centralizar los localizadores en Page Objects es el contrato que
mantiene estables las definiciones de pasos cuando la UI cambia. Incumplir esta regla
convierte el desplazamiento de localizadores en un refactor global.

### II. Gherkin Declarativo

Los archivos de feature DEBEN describir *qué* hace el sistema, no *cómo* lo conduce
la automatización. La redacción de los pasos DEBE ser legible para el negocio y
reutilizable entre escenarios. Los detalles de implementación (IDs de botones,
selectores CSS, esperas) NO DEBEN aparecer en los archivos `.feature`.

**Justificación**: El Gherkin declarativo desacopla los criterios de aceptación de la
implementación, preserva la legibilidad para partes interesadas no técnicas y evita
escenarios imperativos frágiles.

### III. Independencia de Escenarios

Cada escenario DEBE ser completamente autocontenido. Ningún escenario DEBE depender
del estado del navegador, datos o efectos secundarios producidos por otro escenario.
La configuración y el desmontaje de WebDriver DEBEN ocurrir por escenario,
gestionados por los hooks de Serenity/Cucumber.

**Justificación**: La independencia es la condición mínima para una ejecución
paralela confiable y para aislar fallos a un único escenario.

### IV. Alcance Acotado (INNEGOCIABLE)

Este repositorio DEBE contener exactamente **2 escenarios Cucumber**: un flujo
positivo y un flujo negativo. Agregar un tercer escenario requiere una enmienda a
esta constitución. El patrón Screenplay NO DEBE introducirse. No se permiten archivos
de feature adicionales ni esquemas de escenario que superen el límite de 2.

**Justificación**: Un alcance deliberadamente pequeño previene la expansión del
scope, mantiene el ejemplo enfocado y garantiza que ambos escenarios reciban
atención completa.

### V. Simplicidad y Nombres Semánticos

- Los nombres de clases, métodos y variables DEBEN transmitir intención sin
  necesidad de comentarios en línea.
- El código comentado NO DEBE existir en ninguna clase comprometida en el repositorio.
- La arquitectura DEBE ser la mínima suficiente para la tarea: sin capas auxiliares,
  utilidades ni abstracciones introducidas para uso futuro hipotético.
- No se creará una capa adicional de pruebas para el propio framework de
  automatización salvo que exista lógica auxiliar no trivial que lo justifique.

**Justificación**: El código de automatización es código de producción para QA.
DEBE ser tan mantenible y legible como el código de la aplicación. El código
comentado y la sobreingeniería son indicadores de deuda técnica, no de precaución.

## Stack Tecnológico

El siguiente stack es obligatorio y NO DEBE reemplazarse ni complementarse con
alternativas:

| Aspecto | Elección |
|---|---|
| Lenguaje | Java (versión LTS compatible con Serenity BDD) |
| Build tool | Gradle |
| Framework BDD | Serenity BDD |
| Runner | Cucumber |
| Automatización UI | Selenium WebDriver |
| Estrategia de Page Object | POM + Page Factory (`@FindBy`) |

Las versiones de dependencias DEBEN declararse explícitamente en `build.gradle`.
No se permite dependencia implícita de versiones transitivas para las dependencias
principales de automatización.

## Puertas de Calidad

Las siguientes puertas DEBEN superarse antes de considerar completo cualquier escenario:

1. **Puerta de localizadores**: todos los localizadores `@FindBy` están únicamente en
   clases Page Object.
2. **Puerta de Gherkin**: los pasos del archivo de feature no contienen detalles
   técnicos de implementación.
3. **Puerta de independencia**: cada escenario pasa cuando se ejecuta de forma aislada
   (`./gradlew clean test -Dcucumber.filter.tags="@<tag>"`).
4. **Puerta de alcance**: existen exactamente 2 escenarios en el repositorio.
5. **Puerta de nombres**: ninguna clase, método ni variable requiere un comentario en
   línea para explicar su propósito.
6. **Puerta de reporte**: `./gradlew clean test aggregate` genera un reporte HTML de
   Serenity en `target/site/serenity/`.

## Gobernanza

Esta constitución prevalece sobre cualquier otra guía de prácticas o documento de
convenciones en este repositorio. Los conflictos DEBEN resolverse a favor de la
constitución.

**Procedimiento de enmienda**:
1. Abrir un pull request que modifique este archivo con una justificación clara.
2. Incrementar la versión siguiendo versionado semántico:
   - MAYOR: eliminación o redefinición de un principio existente.
   - MENOR: adición de un nuevo principio o sección.
   - PARCHE: clarificación o corrección de redacción sin cambio semántico.
3. Actualizar `LAST_AMENDED_DATE` con la fecha de la enmienda.
4. Propagar los cambios a las plantillas afectadas listadas en el Informe de
   Sincronización.

**Revisión de cumplimiento**: cada pull request DEBE verificar las Puertas de Calidad
antes del merge. El revisor es responsable de confirmar el cumplimiento.

**Versión**: 1.0.0 | **Ratificada**: 2026-03-20 | **Última enmienda**: 2026-03-20
