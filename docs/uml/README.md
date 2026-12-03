# Diagramas UML · Patrón Multiton

Las **fuentes oficiales** son los archivos PlantUML (`.puml`) de esta carpeta. Junto a cada uno está su
exportación en **PNG** y **SVG**.

| Diagrama | Tipo UML | Fuente PlantUML | Exportación |
|----------|----------|-----------------|-------------|
| Roles del patrón Multiton | **Clases** | [`diagrama-clases.puml`](diagrama-clases.puml) | [PNG](diagrama-clases.png) · [SVG](diagrama-clases.svg) |
| CU-12 Moler cada origen en su propio molino | **Secuencia** | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) | [PNG](diagrama-secuencia.png) · [SVG](diagrama-secuencia.svg) |
| Actor y caso de uso | Casos de uso | [`diagrama-casos-de-uso.puml`](diagrama-casos-de-uso.puml) | [PNG](diagrama-casos-de-uso.png) · [SVG](diagrama-casos-de-uso.svg) |
| Paquetes del proyecto | Paquetes | [`diagrama-paquetes.puml`](diagrama-paquetes.puml) | [PNG](diagrama-paquetes.png) · [SVG](diagrama-paquetes.svg) |

## Cómo regenerar las exportaciones

```bash
./scripts/generar-diagramas.sh
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para
  clases, paquetes y casos de uso, y un script de Python para la secuencia. Así se generaron las imágenes
  incluidas, porque en el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido
  (clases, roles, relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code** también se pueden ver y exportar con la extensión *PlantUML* (jebbs.plantuml):
  abrir el `.puml` → `Alt+D` para la vista previa → *Export Current Diagram*.

## Roles del patrón en el diagrama de clases

| Estereotipo | Elemento | Rol |
|-------------|----------|-----|
| `«Multiton»` | `MolinoCafe` | Constructor privado; obtiene instancias con `para(clave)` / `paraCodigo(texto)` |
| `«registro»` | `INSTANCIAS` (`EnumMap<OrigenGrano, MolinoCafe>`) | Asocia cada clave válida con su instancia única (la agregación sobre sí misma) |
| `«Clave»` | `OrigenGrano` (enum) | Conjunto cerrado de claves válidas |
| Sección *registro (synchronized)* | `para`, `paraCodigo`, `instanciasCreadas`, `retirar`, `retirarTodos` | Acceso al registro y control del ciclo de vida |
| `«Cliente»` | `CasoUsoMolerPorOrigen` | Pide molinos por clave y muele |

La nota del diagrama resume el comportamiento ante claves inválidas y el ciclo de vida.

## Diagrama de clases

![Diagrama de clases](diagrama-clases.png)

## Diagrama de secuencia

Muestra que Ana (`para(CHIAPAS)`) y Luis (`paraCodigo("chiapas")`) reciben **el mismo** molino, que
Sofía (`para(VERACRUZ)`) recibe **otro**, que `paraCodigo("Brasil")` termina en error y que, tras
`retirar(VERACRUZ)`, la siguiente solicitud crea un molino **nuevo**.

![Diagrama de secuencia](diagrama-secuencia.png)

## Casos de uso y paquetes

| | |
|---|---|
| ![Casos de uso](diagrama-casos-de-uso.png) | ![Paquetes](diagrama-paquetes.png) |
