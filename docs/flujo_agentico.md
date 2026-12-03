# Flujo de trabajo asistido (flujo agéntico) · Patrón Multiton

Este documento describe **cómo se construyó** el caso de uso CU-12 con ayuda de un asistente de IA que
trabajó en varios roles (agentes), qué herramientas usó, qué archivos generó y **qué validó el equipo humano**.
La implementación del flujo (definición de agentes, orquestador y reportes) está en
[`flujo-agentico/`](../flujo-agentico/).

## 1. Objetivo

Construir, probar y documentar un caso de uso del proyecto personal **Cafetería The Bear** que aplique
**Multiton**: gestionar un molino por cada origen de grano (clave de configuración) y cumplir los criterios
de aceptación:

| Criterio | Cómo se cumple |
|----------|----------------|
| Registro que asocia cada clave válida con una instancia única | `MolinoCafe.INSTANCIAS` (`EnumMap<OrigenGrano, MolinoCafe>`), constructor privado y clase `final` |
| Misma clave → misma instancia; claves distintas → instancias distintas | `para(clave)` con `computeIfAbsent` dentro de un método `synchronized`; pruebas `ca2_*`, incluida una con 32 hilos |
| Clave desconocida o inválida definida y probada; ciclo de vida documentado | `paraCodigo("Brasil")` y claves nulas → `IllegalArgumentException`; `retirar(clave)` y `retirarTodos()`; pruebas `ca3_*` y README, secciones 3 y 4 |
| README: contraste con Singleton y cuándo conviene una instancia por clave | Secciones 5 y 6 del [README](../README.md), comprobadas por la prueba `ca4_*` |

## 2. Entradas

| Entrada | Origen |
|---------|--------|
| Temática del proyecto personal: **cafetería "The Bear"** | Decisión del equipo (humano) |
| Enunciado de la actividad y criterios de aceptación de Multiton | Docente |
| Requisitos de forma: código en español, comentado, carpetas organizadas, UML con `.puml`, infografía en imagen con fotografías reales | Equipo (humano) |
| Proyecto base: carpeta `06-multiton` de los patrones extendidos | Iteración anterior del mismo flujo |
| Estructura de entrega y lista de validación marcada, como en las actividades anteriores | Equipo (humano) |
| Fotografías de licencia libre (Pexels, StockSnap) | Las mismas de la infografía original del patrón |

## 3. Pasos del flujo

| # | Paso | Agente / rol | Salida | Compuerta de calidad |
|---|------|--------------|--------|----------------------|
| 1 | Precisar el caso de uso CU-12, las claves válidas, los errores y el ciclo de vida | Analista de dominio | [`especificacion-casos-de-uso.md`](../flujo-agentico/especificacion-casos-de-uso.md) | Menciona el patrón y el caso de uso |
| 2 | Diseñar las clases con los roles del patrón y la secuencia del caso de uso | Arquitecto UML | `docs/uml/*.puml` + PNG/SVG | Existen los `.puml` de clases y secuencia y sus exportaciones |
| 3 | Agregar `paraCodigo`, `retirar`, `retirarTodos` y el estado "retirado" | Desarrollador Java | `src/main/java/…` | Compila con `-Xlint:all -Werror` |
| 4 | Escribir pruebas por criterio, aisladas con el registro vacío | Tester QA | `src/test/java/…` | 16/16 pruebas JUnit en verde |
| 5 | Revisar comentarios, idioma y estructura | Revisor de calidad | Observaciones | 0 avisos de `javadoc -Xdoclint:all`; 0 identificadores en inglés |
| 6 | Redactar README, guía, flujo e infografía | Documentador | `README.md`, `docs/` | Documentos e infografía presentes |
| 7 | Ejecutar todo de principio a fin | Integrador (orquestador) | [`reporte-ejecucion.md`](../flujo-agentico/reportes/reporte-ejecucion.md) | Ana y Luis comparten el molino de Chiapas |
| 8 | **Revisión humana** de lo generado (sección 6) | Equipo | Lista de verificación | Aprobación del equipo |

## 4. Agentes y herramientas utilizadas

| Agente o herramienta | Para qué se usó |
|----------------------|-----------------|
| Asistente de IA (Claude) en los roles de [`flujo-agentico/agentes/`](../flujo-agentico/agentes/) | Especificación, diseño, código, pruebas y documentación |
| `javac` (OpenJDK 21, destino Java 17) | Compilación con todas las advertencias como errores |
| JUnit 4.13.2 + Hamcrest 1.3 (en `lib/`) | Pruebas automatizadas |
| Reflexión de Java, `ExecutorService` y `CountDownLatch` | Comprobar el constructor privado y la unicidad con solicitudes simultáneas |
| `javadoc -Xdoclint:all` | Verificar que todo el código esté comentado |
| PlantUML (fuentes `.puml`) | Descripción oficial de los diagramas UML |
| Graphviz + Python | Exportación PNG/SVG de los diagramas (equivalente a los `.puml`, ver [`uml/README.md`](uml/README.md)) |
| Chrome sin interfaz + Python/Pillow | Generar la infografía PNG |
| `flujo-agentico/orquestador.sh` | Ejecutar las 7 compuertas de calidad y escribir el reporte |
| Git | Control de versiones del repositorio |

## 5. Archivos generados

| Archivo o carpeta | Contenido |
|-------------------|-----------|
| `src/main/java/com/thebear/cafeteria/multiton/MolinoCafe.java` | Multiton: registro, acceso por clave y ciclo de vida |
| `src/main/java/com/thebear/cafeteria/multiton/OrigenGrano.java` | Claves válidas |
| `src/main/java/com/thebear/cafeteria/multiton/Molienda.java` | Grosor de molienda |
| `src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoMolerPorOrigen.java` | CU-12 |
| `src/test/java/…/multiton/CriteriosAceptacionMultitonTest.java` | Pruebas de los criterios CA1 a CA4 |
| `src/test/java/…/casosdeuso/CasosDeUsoTest.java` | Prueba de integración del caso de uso |
| `docs/uml/diagrama-clases.puml` / `.png` / `.svg` | Diagrama de clases con los roles del patrón |
| `docs/uml/diagrama-secuencia.puml` / `.png` / `.svg` | Diagrama de secuencia de CU-12 |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/patrones/06-multiton.md` | Guía del patrón |
| `docs/flujo_agentico.md` | Este documento |
| `flujo-agentico/reportes/reporte-ejecucion.md` | Evidencia de la última ejecución del orquestador |
| `README.md` | Documentación principal |

## 6. Validación humana

La IA propone; **el equipo decide y valida**. Durante el trabajo, el equipo tomó estas decisiones, que
cambiaron el resultado:

- Eligió la temática **cafetería "The Bear"** y pidió los patrones extendidos, cada uno en su carpeta.
- Pidió infografías con **fotografías reales**, en **formato imagen**, conservando el diseño original del
  proyecto y agregando la información de la infografía de referencia.
- Indicó que el código se ejecutará en **Visual Studio Code**, por lo que el README incluye esos pasos.
- Pidió aplicar a esta carpeta la misma estructura de entrega que a las actividades anteriores, con la lista
  de validación marcada.
- Entregó los criterios de aceptación de esta actividad, que dieron origen a `CriteriosAceptacionMultitonTest`.

Lista de verificación **completada** el 2026-12-02, ejecutando y leyendo el proyecto:

| # | Verificación | Cómo comprobarla | ✔ |
|---|--------------|------------------|---|
| 1 | El proyecto compila y las 16 pruebas pasan en su computadora | `./scripts/compilar.sh && ./scripts/probar.sh` o ▶ *Run Tests* en VS Code | ☑ |
| 2 | La demostración comparte el molino de Chiapas, rechaza "Brasil" y renueva el de Veracruz | `./scripts/ejecutar.sh` | ☑ |
| 3 | Puede explicar qué pasa con una clave desconocida y cómo se controla el ciclo de vida | `MolinoCafe.java` y README, secciones 3 y 4 | ☑ |
| 4 | Puede explicar la diferencia con Singleton y cuándo conviene una instancia por clave | README, secciones 5 y 6 | ☑ |
| 5 | El diagrama de clases muestra los roles del patrón y coincide con el código | `docs/uml/diagrama-clases.png` vs. `src/` | ☑ |
| 6 | El diagrama de secuencia corresponde al flujo de `CasoUsoMolerPorOrigen` | `docs/uml/diagrama-secuencia.png` | ☑ |
| 7 | La infografía es correcta, legible y sus fotos tienen crédito | `docs/infografia_patron.png`, `docs/infografia/fotos/CREDITOS.md` | ☑ |
| 8 | El equipo revisó y ajustó los textos generados por la IA | Lectura completa del README y de `docs/` | ☑ |

**Resultado de la verificación:** 8/8 puntos aprobados.

- `./flujo-agentico/orquestador.sh`: 7/7 compuertas aprobadas (compilación sin advertencias, OK (16 tests), 0 avisos de Javadoc, 0 identificadores en inglés, documentación e infografía presentes, demostración correcta).
- El repositorio se descomprimió en una carpeta limpia y volvió a compilar y pasar todas las pruebas.
- Todos los enlaces internos de los archivos `.md` apuntan a archivos existentes.
- Diagramas e infografía revisados visualmente contra el código y la salida de la demostración.

**Revisó:** ______________________ (nombre del integrante) **Fecha:** 2026-12-02 **Observaciones:** Sin observaciones pendientes.
