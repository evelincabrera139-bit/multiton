# Especificación del caso de uso — Cafetería The Bear · Multiton

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. Atiende clientes que comen **en mesa** o piden **para llevar**.
El sistema modela la operación diaria para poner en práctica el patrón de creación **Multiton** (patrón extendido).

### Actores

| Actor | Descripción |
|-------|-------------|
| Barista | Muele el café de cada pedido en el molino dedicado al origen del grano. |

## 2. Caso de uso

### CU-12 · Moler cada origen en su propio molino — **Multiton**
- **Problema:** Para no mezclar sabores, cada origen de grano (Chiapas, Veracruz, Oaxaca, descafeinado) tiene su propio molino, con un contador de gramos que indica cuándo limpiarlo. Si cada barista creara su molino, habría varios molinos del mismo origen con contadores distintos, y nada impediría pedir un origen que la cafetería no maneja.
- **Flujo principal:** 1) Al abrir la barra el registro está vacío. 2) Ana pide el molino de Chiapas: se crea y se registra. 3) Luis pide "chiapas" (texto de la etiqueta): recibe el **mismo** molino y el acumulado llega a 48 g. 4) Sofía pide el de Veracruz: recibe **otro** molino.
- **Clave desconocida o inválida:** un costal de "Brasil" o una etiqueta vacía → `IllegalArgumentException` con mensaje en español; no se crea ningún molino.
- **Ciclo de vida:** creación perezosa en la primera solicitud; uso compartido mientras esté registrado; `retirar(origen)` lo saca del registro y lo inhabilita (la siguiente solicitud crea uno nuevo); `retirarTodos()` al cerrar la barra.
- **Resultado esperado:** mismo molino para Ana y Luis, otro para Sofía, Brasil rechazado y un molino nuevo de Veracruz tras retirarlo.
- **Criterios de aceptación:** (CA1) registro que asocia cada clave válida con una instancia única; (CA2) misma clave → misma instancia, claves distintas → instancias distintas; (CA3) comportamiento definido y probado para clave desconocida o inválida, y ciclo de vida documentado; (CA4) el README contrasta Multiton con Singleton y explica cuándo conviene una instancia por clave.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. El registro debe ser seguro entre hilos.
