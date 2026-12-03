# Multiton (Multitón)

> Patrón creacional (extendido) · Caso de uso: **CU-12 Moler cada origen en su propio molino** · Paquete: `com.thebear.cafeteria.multiton`

![Granos de café en el tostador](../infografia/fotos/mu-tostado.jpg)
*Granos de café en el tostador. Foto: Sarah (Pexels License), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

Generalización del Singleton: en lugar de una sola instancia global, mantiene **una única instancia por clave** en un registro interno. Quien pide la instancia de una clave recibe siempre la misma; claves distintas dan instancias distintas.

## 2. Problema en la Cafetería The Bear

Para no mezclar sabores, cada origen de grano (Chiapas, Veracruz, Oaxaca, descafeinado) tiene su propio molino con su contador de gramos para la limpieza. Si cada barista hiciera `new MolinoCafe(CHIAPAS)`, habría varios "molinos de Chiapas" con contadores distintos; y un Singleton solo permitiría un molino para todo.

## 3. Solución aplicada

`MolinoCafe` tiene constructor privado y un registro `EnumMap<OrigenGrano, MolinoCafe>`. `MolinoCafe.para(origen)` crea el molino la primera vez y luego devuelve siempre el mismo. Como las claves son un `enum`, nunca hay más de 4 molinos. `paraCodigo("Brasil")` rechaza orígenes desconocidos y `retirar(origen)` / `retirarTodos()` controlan el ciclo de vida.

## 4. Participantes

| Rol en el patrón | Clase(s) | Responsabilidad |
|---|---|---|
| Multiton | `MolinoCafe` | Una instancia por clave, registro interno y acceso con `para(clave)`. |
| Claves | `OrigenGrano` | Conjunto acotado de orígenes. |
| Cliente | `CasoUsoMolerPorOrigen` | Pide el molino del origen que necesita. |

## 5. Diagrama de clases UML

![Diagrama UML de Multiton](../uml/diagrama-clases.svg)

Fuente PlantUML: [`docs/uml/diagrama-clases.puml`](../uml/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
private static final Map<OrigenGrano, MolinoCafe> INSTANCIAS = new EnumMap<>(OrigenGrano.class);

private MolinoCafe(OrigenGrano origen) {          // constructor privado
    this.origen = origen;
}

public static synchronized MolinoCafe para(OrigenGrano origen) {
    if (origen == null) {
        throw new IllegalArgumentException("Se debe indicar el origen del grano");
    }
    return INSTANCIAS.computeIfAbsent(origen, MolinoCafe::new);   // una por clave
}
```

## 7. Ventajas

- Controla el número de instancias: exactamente una por clave.
- Estado compartido coherente por clave (contador de gramos de cada molino).
- Creación perezosa: el molino de un origen se crea solo si se usa.

## 8. Desventajas

- Es estado global: dificulta las pruebas (hay que limpiar los molinos entre pruebas).
- Si las claves no están acotadas, el registro puede crecer sin control.
- Hereda las críticas del Singleton (acoplamiento oculto).

## 9. ¿Cuándo usarlo?

Cuando debe existir una instancia por categoría: conexiones por base de datos, registros por nombre (`Logger.getLogger(nombre)`), cajas por turno, molinos por origen.

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/multiton/CriteriosAceptacionMultitonTest.java`](../../src/test/java/com/thebear/cafeteria/multiton/CriteriosAceptacionMultitonTest.java)

## 11. Infografía

![Infografía de Multiton](../infografia_patron.png)

---
[← Volver al README](../../README.md)
