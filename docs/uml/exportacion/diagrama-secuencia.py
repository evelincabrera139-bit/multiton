"""
diagrama-secuencia.py
Exportación equivalente a diagrama-secuencia.puml. Genera el diagrama de SECUENCIA UML del caso de uso CU-12 "Moler cada origen en su propio molino" (patrón Multiton).

Graphviz no dibuja bien diagramas de secuencia, así que este pequeño script
produce el SVG directamente. Se ejecuta desde scripts/generar-diagramas.sh:

    python3 diagrama-secuencia.py <carpeta_salida>
"""
import html
import pathlib
import sys

# Participantes (líneas de vida), de izquierda a derecha.
PARTICIPANTES = [
    ('Barista', 'Actor'),
    (':CasoUsoMolerPorOrigen', 'Cliente'),
    ('MolinoCafe', 'Multiton (registro)'),
    (':MolinoCafe CHIAPAS', 'Instancia'),
    (':MolinoCafe VERACRUZ', 'Instancia'),
]

# Mensajes: (origen, destino, texto, es_respuesta)
MENSAJES = [
    (0, 1, 'ejecutar()', False),
    (1, 2, 'retirarTodos()  (apertura)', False),
    (1, 2, 'para(CHIAPAS)  (Ana)', False),
    (2, 3, 'new MolinoCafe(CHIAPAS)  (1.ª vez)', False),
    (2, 1, 'molino CHIAPAS', True),
    (1, 2, 'paraCodigo("chiapas")  (Luis)', False),
    (2, 1, 'el MISMO molino CHIAPAS', True),
    (1, 2, 'para(VERACRUZ)  (Sofía)', False),
    (2, 4, 'new MolinoCafe(VERACRUZ)', False),
    (2, 1, 'molino VERACRUZ (otro)', True),
    (1, 3, 'moler(18 g) / moler(30 g) → 48 g', False),
    (1, 2, 'paraCodigo("Brasil")', False),
    (2, 1, 'IllegalArgumentException', True),
    (1, 2, 'retirar(VERACRUZ)', False),
    (2, 4, 'marcar retirado', False),
    (1, 2, 'para(VERACRUZ)', False),
    (2, 1, 'molino VERACRUZ NUEVO (0 g)', True),
    (1, 0, 'bitácora', True),
]

ANCHO_COL, MARGEN_X, Y_CAJA, ALTO_CAJA, PASO = 260, 30, 60, 46, 38
CAFE, CREMA, TINTA = "#6b4226", "#f6efe6", "#2b1d14"


def x_de(i):
    """Coordenada X del centro de la línea de vida i."""
    return MARGEN_X + ANCHO_COL * i + ANCHO_COL // 2


def generar():
    """Construye el documento SVG completo y lo devuelve como texto."""
    ancho = MARGEN_X * 2 + ANCHO_COL * len(PARTICIPANTES) + 60
    y0 = Y_CAJA + ALTO_CAJA + 30
    alto = y0 + PASO * len(MENSAJES) + 40
    p = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{ancho}" height="{alto}" '
         f'font-family="DejaVu Sans, Helvetica, sans-serif" font-size="11">',
         f'<rect width="100%" height="100%" fill="white"/>',
         '<defs><marker id="f" markerWidth="10" markerHeight="8" refX="9" refY="4" orient="auto">'
         f'<path d="M0,0 L10,4 L0,8 Z" fill="{TINTA}"/></marker>'
         '<marker id="a" markerWidth="10" markerHeight="8" refX="9" refY="4" orient="auto">'
         f'<path d="M0,0 L10,4 L0,8" fill="none" stroke="{TINTA}"/></marker></defs>',
         f'<text x="{ancho/2}" y="30" text-anchor="middle" font-size="15" font-weight="bold">'
         'Secuencia · CU-12 Moler cada origen en su propio molino</text>']
    for i, (nombre, rol) in enumerate(PARTICIPANTES):
        x = x_de(i)
        p.append(f'<line x1="{x}" y1="{Y_CAJA+ALTO_CAJA}" x2="{x}" y2="{alto-20}" '
                 f'stroke="{CAFE}" stroke-dasharray="5,4"/>')
        p.append(f'<rect x="{x-105}" y="{Y_CAJA}" width="210" height="{ALTO_CAJA}" rx="4" '
                 f'fill="{CREMA}" stroke="{CAFE}"/>')
        p.append(f'<text x="{x}" y="{Y_CAJA+19}" text-anchor="middle" font-size="8" '
                 f'fill="{CAFE}">«{html.escape(rol)}»</text>')
        p.append(f'<text x="{x}" y="{Y_CAJA+35}" text-anchor="middle" font-weight="bold" '
                 f'text-decoration="underline">{html.escape(nombre)}</text>')
    for n, (o, d, texto, respuesta) in enumerate(MENSAJES):
        y = y0 + PASO * n
        t = html.escape(texto)
        if o == d:  # mensaje a sí mismo
            x = x_de(o)
            p.append(f'<path d="M{x},{y-6} h28 v14 h-26" fill="none" stroke="{TINTA}" '
                     f'marker-end="url(#f)"/>')
            p.append(f'<text x="{x+34}" y="{y+4}">{t}</text>')
            continue
        x1, x2 = x_de(o), x_de(d)
        estilo = 'stroke-dasharray="5,3" marker-end="url(#a)"' if respuesta else 'marker-end="url(#f)"'
        p.append(f'<line x1="{x1}" y1="{y}" x2="{x2}" y2="{y}" stroke="{TINTA}" {estilo}/>')
        p.append(f'<text x="{(x1+x2)/2}" y="{y-5}" text-anchor="middle">{t}</text>')
    p.append('</svg>')
    return "\n".join(p)


if __name__ == "__main__":
    salida = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else ".")
    (salida / (pathlib.Path(__file__).stem + ".svg")).write_text(generar(), encoding="utf-8")
    print("  ✔ " + pathlib.Path(__file__).stem + " (svg)")
