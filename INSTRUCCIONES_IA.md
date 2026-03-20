# Insumo para Spec Kit — AUTO_FRONT_POM_FACTORY

Este archivo **no** es una meta-instrucción para crear carpetas.  
Es el contenido base que tú, como humano, puedes usar al ejecutar Spec Kit en:

- `/constitution`
- `/specify`
- `/plan`

El objetivo es definir correctamente lo que se pide para este repositorio, sin agregar alcance inventado ni sobreingeniería.

---

## Contexto del repositorio

- Tipo de automatización: **Front-End**
- Patrón requerido: **POM + Page Factory**
- Stack requerido: **Java + Gradle + Serenity BDD + Cucumber + Selenium**
- Aplicación objetivo: **TicketRush**
- Frontend esperado: `http://localhost:3000`
- Código fuente del frontend a analizar: `/home/jorge-ruiz/Documentos/Sofka/MVP TicketRush/ticketing_project_week0/frontend`
- Flujo funcional objetivo: compra de tickets desde `/buy` y `/buy/{id}`

Requerimientos de este repo:
- deben existir **2 escenarios independientes**,
- deben incluir **1 positivo** y **1 negativo**,
- deben ser sobre una aplicación propia ya construida,
- no se debe usar Screenplay aquí,
- no se debe agregar complejidad fuera de lo solicitado.

Importante:
- el enunciado define el tipo de automatización, el patrón, el stack y la cantidad/tipo de escenarios,
- el enunciado **no impone explícitamente un encarpetado concreto**,
- por eso la estructura de paquetes y carpetas debe aparecer como **decisión técnica en `/plan`**, no como falso requisito del negocio.
- aun así, si en otro punto del enunciado como Screenplay se percibe una estructura mínima esperada, eso sí da una pista útil sobre el nivel de formalidad del entregable,
- esa pista debe traducirse en POM como una organización mínima, clara y coherente, pero **sin copiar la estructura propia de Screenplay**.
- el diseño del POM no debe basarse en conjeturas: debe salir de analizar la UI real en ejecución y, cuando sea posible, el código fuente del frontend.

---

## Contenido sugerido para `/constitution`

Usa algo de este estilo como prompt/contenido para `/constitution`:

```md
Define la constitución mínima de un repositorio de automatización Front-End para TicketRush.

Condiciones obligatorias:
- lenguaje: Java
- build tool: Gradle
- framework: Serenity BDD
- runner: Cucumber
- automatización UI: Selenium WebDriver
- patrón obligatorio: POM + Page Factory con @FindBy

Reglas de alcance:
- este repositorio solo cubrirá 2 escenarios
- los 2 escenarios deben ser independientes
- debe existir 1 flujo positivo y 1 flujo negativo
- no incluir Screenplay en este repositorio
- no agregar más escenarios que los exigidos

Reglas de calidad:
- nombres semánticos en clases, métodos y variables
- ausencia de código comentado dentro de clases
- Gherkin declarativo enfocado en comportamiento
- arquitectura simple, suficiente para implementar lo pedido, sin sobreingeniería
- usar una estructura mínima reconocible para un proyecto Serenity con POM, aunque el enunciado no fije carpetas exactas
- todo el código debe estar en inglés
- la documentación puede estar en español
- el código debe ser lo bastante claro como para no requerir comentarios explicativos
- no crear una capa adicional de pruebas para validar la propia automatización, salvo que exista lógica auxiliar no trivial que realmente lo justifique

Resultado esperado:
- proyecto ejecutable con Gradle
- reporte Serenity generado
- README con pasos de ejecución
```

---

## Contenido sugerido para `/specify`

Usa algo de este estilo como prompt/contenido para `/specify`:

```md
Especifica el alcance funcional del repositorio AUTO_FRONT_POM_FACTORY para TicketRush.

Sistema bajo prueba:
- frontend TicketRush en http://localhost:3000
- página de compra: /buy
- detalle de compra por evento: /buy/{id}
- código fuente del frontend: /home/jorge-ruiz/Documentos/Sofka/MVP TicketRush/ticketing_project_week0/frontend

Necesito exactamente 2 historias de usuario simples y 2 escenarios derivados, sin agregar más.

La especificación funcional debe apoyarse en la interfaz real del sistema. Si hace falta identificar páginas, formularios, botones, mensajes o selectores estables, deben inferirse a partir del frontend real y no inventarse.

Historias de usuario base:

HU-POM-01
Como comprador
Quiero ingresar a la página de compra y abrir el detalle de un evento disponible
Para iniciar la compra de tickets.

HU-POM-02
Como comprador
Quiero intentar comprar un ticket sin ingresar correo
Para validar que el sistema exige ese dato obligatorio.

Escenario 1: positivo
- el usuario entra a /buy
- existe al menos un evento disponible
- el usuario selecciona un evento disponible
- el sistema navega al detalle del evento
- el formulario de compra es visible

Escenario 2: negativo
- el usuario entra al detalle de compra de un evento válido
- deja vacío el campo correo
- intenta comprar
- el sistema informa que el email es requerido

Restricciones:
- no agregar más escenarios
- no convertir esto en una suite completa
- no mezclar Screenplay
- mantener el alcance exactamente en lo pedido
- no pedir pruebas adicionales sobre la propia automatización como parte del alcance base
- no definir Page Objects a partir de supuestos; deben reflejar la estructura observable del SUT
```

---

## Contenido sugerido para `/plan`

Usa algo de este estilo como prompt/contenido para `/plan`:

```md
Genera un plan técnico para implementar AUTO_FRONT_POM_FACTORY sobre TicketRush.

Restricciones:
- usar Java + Gradle + Serenity BDD + Cucumber + Selenium
- usar patrón POM + Page Factory
- solo 2 escenarios independientes
- no agregar componentes innecesarios

El plan debe incluir únicamente:
- estructura base del proyecto Gradle
- dependencias mínimas necesarias
- configuración mínima de serenity.conf
- organización básica de paquetes
- pages necesarias y solo las necesarias
- step definitions necesarias y solo las necesarias
- runners necesarios
- archivos feature necesarios
- estrategia mínima de datos de prueba para independencia
- criterio final de ejecución con generación de reporte Serenity

El plan debe indicar de dónde sale el diseño del POM:
- análisis del frontend en ejecución en http://localhost:3000
- revisión del código fuente ubicado en /home/jorge-ruiz/Documentos/Sofka/MVP TicketRush/ticketing_project_week0/frontend
- definición de páginas y elementos con base en la UI real

Aclara explícitamente qué decisiones provienen del requerimiento y cuáles son decisiones técnicas de implementación. La estructura de carpetas y paquetes debe presentarse como decisión técnica, porque no viene prescrita por el enunciado.

Usa como referencia implícita una estructura mínima esperada de un proyecto serio de automatización UI con Serenity, por ejemplo:
- `src/test/resources/features`
- `src/test/java` con separación clara entre `pages`, `stepdefinitions`, `runners` y, solo si hace falta, `hooks`, `utils` o `constants`

No copiar artefactos ni capas de Screenplay como `tasks`, `interactions`, `questions` o `actors`, porque eso pertenece a otro patrón.

Si se usan `utils` o `constants`, deben existir solo para resolver duplicación real o mejorar legibilidad técnica. No deben convertirse en una capa genérica artificial.

No quiero roadmap, fases largas ni arquitectura empresarial. Solo un plan corto y suficiente para implementar lo pedido.
```

---

## Criterio de implementación que debe respetar la IA

Cuando avances después de `/plan`, la IA debe respetar esto:

- patrón obligatorio: **POM + Page Factory**
- usar `@FindBy`
- 2 escenarios exactos:
  - positivo: abrir evento disponible y visualizar formulario de compra
  - negativo: intentar comprar sin correo y validar mensaje
- no agregar capas extra
- no agregar helpers genéricos innecesarios
- permitir `constants` o `utils` mínimos si mejoran claridad y evitan duplicación real
- no agregar escenarios fuera de lo pedido
- usar una estructura mínima ordenada y reconocible para Serenity + Cucumber + POM
- todo identificador de código debe quedar en inglés
- la documentación y README pueden quedar en español
- no escribir comentarios dentro de clases Java
- no agregar unit tests o capas de prueba extra para pages, steps o runners, salvo que aparezca lógica auxiliar compleja y reusable que lo justifique de forma clara

---

## Sobre MCP de Playwright

Para este repo **no es necesario**.

Si ayuda durante desarrollo para inspeccionar DOM, puede usarse solo como apoyo exploratorio.  
Pero la automatización final debe:

- ejecutarse con **Serenity + Selenium**,
- funcionar sin IA,
- no depender de MCP para correr.

---

## Resultado que se busca al final

Cuando este repositorio se implemente correctamente, debe quedar con:

- 2 escenarios POM independientes,
- código ejecutable,
- reporte Serenity,
- `README.md` con instrucciones de ejecución.
