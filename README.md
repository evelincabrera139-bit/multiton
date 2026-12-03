# ☕ Cafetería The Bear — Patrón Multiton (extendido)

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Multiton** en Java: la barra tiene
**un molino por cada origen de grano** (Chiapas, Veracruz, Oaxaca y descafeinado). Todos los baristas que
piden el molino de un origen reciben **el mismo**; orígenes distintos tienen **molinos distintos**.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Clave desconocida o inválida](#3-clave-desconocida-o-inválida)
4. [Ciclo de vida de las instancias](#4-ciclo-de-vida-de-las-instancias)
5. [Multiton frente a Singleton](#5-multiton-frente-a-singleton)
6. [¿Cuándo conviene una instancia por clave?](#6-cuándo-conviene-una-instancia-por-clave)
7. [Estructura de carpetas](#7-estructura-de-carpetas)
8. [Requisitos](#8-requisitos)
9. [Instrucciones para ejecutar](#9-instrucciones-para-ejecutar)
10. [Pruebas: comando y resultado](#10-pruebas-comando-y-resultado)
11. [UML, infografía y flujo agéntico](#11-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** Para no mezclar sabores, en The Bear cada **origen de grano** se muele en **su propio
molino**, y cada molino lleva un contador de gramos que indica cuándo limpiar las fresas. Si cada barista
hiciera `new MolinoCafe()`:

- habría varios "molinos de Chiapas" con contadores distintos, y ninguno sabría cuándo limpiar;
- nada impediría pedir un molino para un origen que la cafetería no maneja (un costal de "Brasil");
- no habría forma ordenada de retirar un molino descompuesto o al cerrar la barra.

**Caso de uso CU-12 · Moler cada origen en su propio molino.**

| | |
|---|---|
| **Actor** | Barista |
| **Precondición** | Abre la barra: el registro de molinos está vacío |
| **Flujo principal** | 1. Ana pide el molino de **Chiapas** y muele 18 g: el molino se crea. 2. Luis pide "chiapas" (texto de la etiqueta) y muele 30 g: recibe **el mismo** molino (acumulado 48 g). 3. Sofía pide el de **Veracruz**: recibe **otro** molino. |
| **Flujos alternos** | Costal de "Brasil" o etiqueta vacía → `IllegalArgumentException`; no se crea ningún molino |
| **Ciclo de vida** | Se retira el molino de Veracruz: el anterior ya no puede moler y la siguiente solicitud recibe uno nuevo |
| **Postcondición** | Registro con CHIAPAS y VERACRUZ (máximo posible: 4) |

## 2. Patrón aplicado

**Multiton**: la clase mantiene un **registro** que asocia cada **clave válida** con **una instancia única**;
`para(clave)` crea la instancia la primera vez y después devuelve siempre la misma.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| Multiton | [`MolinoCafe`](src/main/java/com/thebear/cafeteria/multiton/MolinoCafe.java) (`final`, constructor privado) | Única forma de obtener molinos: `para(clave)` y `paraCodigo(texto)` |
| Registro | `INSTANCIAS` (`EnumMap<OrigenGrano, MolinoCafe>`) | Una instancia por clave; como máximo 4 |
| Clave | [`OrigenGrano`](src/main/java/com/thebear/cafeteria/multiton/OrigenGrano.java) (enum) | Conjunto cerrado de claves válidas |
| Control del ciclo de vida | `retirar(clave)`, `retirarTodos()`, `estaRetirado()` | Sacan instancias del registro de forma controlada |
| Cliente | [`CasoUsoMolerPorOrigen`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoMolerPorOrigen.java) | Pide molinos por clave y muele |

```java
private static final Map<OrigenGrano, MolinoCafe> INSTANCIAS = new EnumMap<>(OrigenGrano.class);

private MolinoCafe(OrigenGrano origen) {          // nadie fuera de la clase puede hacer new
    this.origen = origen;
}

public static synchronized MolinoCafe para(OrigenGrano origen) {
    if (origen == null) {
        throw new IllegalArgumentException("Se debe indicar el origen del grano");
    }
    return INSTANCIAS.computeIfAbsent(origen, MolinoCafe::new);   // crea solo la primera vez
}
```

- **Misma clave → misma instancia:** `para(CHIAPAS)` y `paraCodigo("chiapas")` devuelven el mismo objeto y
  comparten el contador de gramos.
- **Claves diferentes → instancias distintas:** cada origen tiene su propio molino y su propio contador.
- **Seguro con varios baristas a la vez:** los métodos del registro son `synchronized`; una prueba con 32 hilos
  y 200 solicitudes simultáneas confirma que sigue habiendo un molino por origen.

## 3. Clave desconocida o inválida

| Solicitud | Comportamiento definido |
|-----------|-------------------------|
| `para(null)` | `IllegalArgumentException("Se debe indicar el origen del grano")` |
| `paraCodigo(null)`, `paraCodigo("")`, `paraCodigo("   ")` | `IllegalArgumentException("La etiqueta del costal no indica el origen")` |
| `paraCodigo("Brasil")` | `IllegalArgumentException("Origen de grano desconocido: Brasil (válidos: CHIAPAS, VERACRUZ, OAXACA, DESCAFEINADO)")` |
| `paraCodigo("  veracruz ")`, `paraCodigo("Oaxaca")` | Válidas: se normalizan mayúsculas, acentos y espacios y se devuelve la instancia de esa clave |
| `retirar(null)` | `IllegalArgumentException` |

En todos los casos de error **no se crea ni se registra ninguna instancia** (las pruebas lo verifican). Como
la clave principal es un `enum`, con `para(OrigenGrano)` es **imposible** pedir una clave que no exista; la
validación de texto (`paraCodigo`) cubre las claves que llegan desde fuera, como la etiqueta de un costal.

## 4. Ciclo de vida de las instancias

```text
 (sin instancia) ──para(clave)──▶ REGISTRADA ──retirar(clave) / retirarTodos()──▶ RETIRADA
                                    ▲   │                                           (ya no muele)
                                    └───┘ para(clave): misma instancia
 Tras retirar, la siguiente para(clave) crea una instancia NUEVA.
```

| Etapa | Qué pasa | Cómo se controla |
|-------|----------|------------------|
| **Creación perezosa** | El molino de un origen se crea en la **primera** solicitud de esa clave; los orígenes que nadie pide no se crean | `computeIfAbsent` en `para(clave)` |
| **Uso compartido** | Mientras esté registrado, toda solicitud con esa clave recibe la misma instancia | Registro `INSTANCIAS` |
| **Mantenimiento** | El molino lleva su contador y exige limpieza a los 5 000 g | `necesitaLimpieza()`, `limpiar()` |
| **Retiro** | Un molino descompuesto o fuera de temporada sale del registro y queda inhabilitado (`moler` lanza `IllegalStateException`) | `retirar(clave)` |
| **Renovación** | La siguiente solicitud con esa clave crea un molino nuevo, con contador en cero | `para(clave)` después de `retirar` |
| **Cierre** | Al cerrar la barra (y entre pruebas) se vacía el registro | `retirarTodos()` |

El registro es la **única** referencia "oficial" a las instancias: `instanciasCreadas()` entrega una copia de
solo lectura, así que nadie puede agregar ni quitar molinos sin pasar por estos métodos.

## 5. Multiton frente a Singleton

| | **Singleton** | **Multiton** (este proyecto) |
|---|---|---|
| ¿Cuántas instancias? | **Una** para toda la aplicación | **Una por clave** (aquí, una por origen: máximo 4) |
| ¿Cómo se obtiene? | `Clase.obtenerInstancia()` | `Clase.para(clave)` |
| ¿Qué guarda la clase? | Un campo `static` con la instancia | Un **mapa** `static` clave → instancia |
| ¿Qué estado comparte? | Uno solo, global | Uno **por clave**, independiente entre claves |
| Errores posibles | Casi ninguno al obtenerla | Clave desconocida o inválida: hay que definir qué pasa |
| Ciclo de vida | Suele vivir toda la aplicación | Se puede crear, retirar y renovar **por clave** |
| Ejemplo en la cafetería | La única caja registradora de la sucursal | Un molino por origen de grano |

En común: constructor privado, acceso por un método estático, creación perezosa y los mismos riesgos de
**estado global** (pruebas que se contaminan si no se vacía el registro, acoplamiento oculto). Un Singleton
es, en el fondo, un Multiton con una sola clave.

## 6. ¿Cuándo conviene una instancia por clave?

**Conviene cuando:**

- cada clave (región, tenant, sucursal, idioma, origen) necesita **su propia** instancia con **su propio
  estado**, pero todos los que usan esa clave deben **compartirla** (el contador de gramos del molino de
  Chiapas);
- las claves son **conocidas y acotadas** (idealmente un `enum`), para que el registro no crezca sin control;
- crear la instancia es costoso o representa un recurso real que no debe duplicarse (una conexión por
  región, un molino físico).

**No conviene cuando:** basta una sola instancia (usa Singleton o, mejor, inyección de dependencias); las
claves son ilimitadas o vienen del usuario sin validar (el registro crecería sin fin); o cada solicitud
necesita su propio objeto independiente (usa un constructor o una fábrica).

**Limitaciones:** es estado global (en las pruebas hay que vaciar el registro: aquí se hace con
`retirarTodos()` antes y después de cada prueba); si las claves no están acotadas el registro puede crecer
sin control; quien guarda una referencia a un molino retirado ya no puede usarlo; y, como el Singleton,
oculta la dependencia a quien lo usa.

## 7. Estructura de carpetas

```text
mt-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a PNG/SVG
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   └── CasoUsoMolerPorOrigen.java      ← CU-12 (cliente)
│   │   └── multiton/
│   │       ├── MolinoCafe.java                 ← Multiton: registro y ciclo de vida
│   │       ├── OrigenGrano.java                ← claves válidas
│   │       └── Molienda.java                   ← grosor de molienda
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── multiton/CriteriosAceptacionMultitonTest.java   ← criterios CA1 a CA4
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/06-multiton.md        ← guía del patrón
│   └── uml/                           ← fuentes .puml y exportaciones PNG/SVG
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 8. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para regenerar diagramas: **PlantUML**, o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 9. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

### Resultado esperado

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Multiton
==============================================

▶ CU-12 Moler cada origen en su propio molino  [Multiton]
----------------------------------------------
  Apertura: molinos en el registro: 0
  Ana: Molino CHIAPAS: 18 g molienda FINA (espresso) · acumulado 18 g
  Luis: Molino CHIAPAS: 30 g molienda MEDIA (filtrado) · acumulado 48 g
  Sofía: Molino VERACRUZ: 100 g molienda GRUESA (prensa francesa / cold brew) · acumulado 100 g
  ¿Ana y Luis usan el mismo molino de CHIAPAS? Sí
  ¿El de VERACRUZ es otro molino? Sí
  Costal "Brasil" rechazado: Origen de grano desconocido: Brasil (válidos: CHIAPAS, VERACRUZ, OAXACA, DESCAFEINADO)
  Costal "  " rechazado: La etiqueta del costal no indica el origen
  Se retira el molino de VERACRUZ; ¿el anterior puede moler? No · ¿la nueva solicitud da otro molino? Sí (acumulado 0 g)
  Molinos en el registro: [CHIAPAS, VERACRUZ] (máximo posible: 4)
```

## 10. Pruebas: comando y resultado

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

Resultado:

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
................
Time: 0.12

OK (16 tests)
```

**Trazabilidad de los criterios de aceptación** (todas en
[`CriteriosAceptacionMultitonTest`](src/test/java/com/thebear/cafeteria/multiton/CriteriosAceptacionMultitonTest.java), 14 pruebas;
cada una empieza y termina con el registro vacío):

| Criterio | Pruebas |
|----------|---------|
| **CA1** · Registro que asocia cada clave válida con una instancia única | `ca1_elRegistroAsociaClaveConInstancia`, `ca1_unaInstanciaPorCadaClaveValida`, `ca1_elRegistroEstaProtegido` |
| **CA2** · Misma clave → misma instancia; claves diferentes → instancias distintas | `ca2_mismaClaveMismaInstancia`, `ca2_textoYEnumDanLaMismaInstancia`, `ca2_clavesDiferentesInstanciasDistintas`, `ca2_unicidadConSolicitudesSimultaneas` (32 hilos) |
| **CA3** · Clave desconocida o inválida y ciclo de vida | `ca3_claveDesconocidaLanzaErrorDefinido`, `ca3_claveInvalidaLanzaErrorDefinido`, `ca3_cicloDeVidaCreacionPerezosa`, `ca3_cicloDeVidaRetiroYRenovacion`, `ca3_cicloDeVidaCierre`, `ca3_reglasDeUsoDeLaInstancia` |
| **CA4** · README: contraste con Singleton y cuándo conviene una instancia por clave | `ca4_elReadmeContrastaConSingletonYExplicaCuando` (comprueba las secciones 3 a 6 de este documento) |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas del caso de uso completo).

El flujo completo (compilación, pruebas, Javadoc sin avisos, diagramas, documentación y demostración) se
comprueba con `./flujo-agentico/orquestador.sh`; su último resultado está en
[`flujo-agentico/reportes/reporte-ejecucion.md`](flujo-agentico/reportes/reporte-ejecucion.md).

## 11. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): fuentes PlantUML (`.puml`) y exportaciones PNG/SVG.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-12) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.png) | ![Secuencia](docs/uml/diagrama-secuencia.png) |

- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  solicitudes al registro, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/06-multiton.md`](docs/patrones/06-multiton.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
