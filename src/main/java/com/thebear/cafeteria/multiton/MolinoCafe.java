package com.thebear.cafeteria.multiton;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * <h2>Patrón Multiton — Un molino por origen de grano</h2>
 *
 * <p>El Multiton generaliza al Singleton: en lugar de <i>una</i> instancia
 * global, mantiene un <b>registro</b> con <b>una instancia por clave</b>. En la barra hay un
 * molino dedicado a cada origen ({@link OrigenGrano}) para no mezclar sabores: todos
 * los baristas que muelen Chiapas usan <b>el mismo</b> molino de Chiapas y
 * comparten su contador de gramos (que indica cuándo limpiar las fresas).</p>
 *
 * <ul>
 *   <li>Constructor privado: nadie hace {@code new MolinoCafe(...)}.</li>
 *   <li>{@link #para(OrigenGrano)} crea el molino la primera vez y luego lo reutiliza.</li>
 *   <li>Como las claves son un {@code enum}, solo existen claves válidas y el número de
 *       instancias está acotado (máximo una por origen).</li>
 *   <li>{@link #paraCodigo(String)} traduce el texto de la etiqueta del costal; un texto
 *       desconocido lanza {@link IllegalArgumentException}.</li>
 * </ul>
 *
 * <h2>Ciclo de vida de las instancias</h2>
 * <ol>
 *   <li><b>Creación perezosa</b>: el molino de un origen se crea en la primera solicitud.</li>
 *   <li><b>Uso compartido</b>: mientras esté registrado, toda solicitud con esa clave recibe la
 *       misma instancia.</li>
 *   <li><b>Retiro</b>: {@link #retirar(OrigenGrano)} lo quita del registro (por ejemplo, porque
 *       se descompuso o termina la temporada de ese origen) y lo marca como retirado; ya no
 *       puede moler. La siguiente solicitud con esa clave crea un molino nuevo.</li>
 *   <li><b>Cierre</b>: {@link #retirarTodos()} vacía el registro al cerrar la barra (y entre pruebas).</li>
 * </ol>
 *
 * <p>Todos los métodos del registro están sincronizados con el candado de la clase: aunque
 * varios baristas pidan el molino de Chiapas a la vez, solo se crea uno.</p>
 */
public final class MolinoCafe {

    /** Gramos tras los cuales hay que limpiar las fresas del molino. */
    public static final int LIMITE_GRAMOS_LIMPIEZA = 5000;

    /** Registro de instancias: una por origen. Se accede con candado de clase. */
    private static final Map<OrigenGrano, MolinoCafe> INSTANCIAS = new EnumMap<>(OrigenGrano.class);

    /** Origen al que está dedicado este molino (su clave en el registro). */
    private final OrigenGrano origen;

    /** Gramos molidos desde la última limpieza. */
    private final AtomicInteger gramosMolidos = new AtomicInteger();

    /** Indica si el molino ya se retiró del registro. */
    private volatile boolean retirado;

    /**
     * Constructor <b>privado</b>: las instancias solo se obtienen con {@link #para(OrigenGrano)}.
     *
     * @param origen origen al que se dedica el molino
     */
    private MolinoCafe(OrigenGrano origen) {
        this.origen = origen;
    }

    /**
     * Devuelve el molino del origen indicado, creándolo la primera vez.
     *
     * @param origen clave del molino
     * @return la instancia única para esa clave
     * @throws IllegalArgumentException si la clave es nula
     */
    public static synchronized MolinoCafe para(OrigenGrano origen) {
        if (origen == null) {
            throw new IllegalArgumentException("Se debe indicar el origen del grano");
        }
        return INSTANCIAS.computeIfAbsent(origen, MolinoCafe::new);
    }

    /**
     * Devuelve el molino a partir del texto de la etiqueta del costal (no distingue
     * mayúsculas, acentos ni espacios extra).
     *
     * @param codigo texto del origen, por ejemplo {@code "Chiapas"} o {@code "veracruz"}
     * @return la instancia única para ese origen
     * @throws IllegalArgumentException si el texto está vacío o no es un origen válido
     */
    public static MolinoCafe paraCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("La etiqueta del costal no indica el origen");
        }
        String clave = Normalizer.normalize(codigo.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT);
        for (OrigenGrano origen : OrigenGrano.values()) {
            if (origen.name().equals(clave)) {
                return para(origen);
            }
        }
        throw new IllegalArgumentException("Origen de grano desconocido: " + codigo + " (válidos: "
                + Arrays.stream(OrigenGrano.values()).map(Enum::name).collect(Collectors.joining(", ")) + ")");
    }

    /**
     * Copia de solo lectura del registro actual.
     *
     * @return origen → molino, solo de los molinos ya creados y no retirados
     */
    public static synchronized Map<OrigenGrano, MolinoCafe> instanciasCreadas() {
        return Collections.unmodifiableMap(new EnumMap<>(INSTANCIAS));
    }

    /**
     * Retira el molino de un origen: sale del registro y ya no puede moler.
     * La siguiente solicitud con esa clave creará un molino nuevo.
     *
     * @param origen clave del molino a retirar
     * @return {@code true} si había un molino registrado para esa clave
     * @throws IllegalArgumentException si la clave es nula
     */
    public static synchronized boolean retirar(OrigenGrano origen) {
        if (origen == null) {
            throw new IllegalArgumentException("Se debe indicar el origen del grano");
        }
        MolinoCafe molino = INSTANCIAS.remove(origen);
        if (molino == null) {
            return false;
        }
        molino.retirado = true;
        return true;
    }

    /**
     * Retira todos los molinos (cierre de la barra). También se usa para aislar las pruebas.
     *
     * @return cuántos molinos se retiraron
     */
    public static synchronized int retirarTodos() {
        int cantidad = INSTANCIAS.size();
        INSTANCIAS.values().forEach(molino -> molino.retirado = true);
        INSTANCIAS.clear();
        return cantidad;
    }

    /**
     * Muele café de este origen.
     *
     * @param gramos   cantidad a moler (mayor que cero)
     * @param molienda grosor de la molienda
     * @return descripción de la molienda realizada
     * @throws IllegalArgumentException si los gramos no son positivos o falta la molienda
     * @throws IllegalStateException    si el molino está retirado o necesita limpieza
     */
    public String moler(int gramos, Molienda molienda) {
        if (gramos <= 0) {
            throw new IllegalArgumentException("Los gramos deben ser mayores que cero");
        }
        Objects.requireNonNull(molienda, "Se debe indicar la molienda");
        if (retirado) {
            throw new IllegalStateException("El molino de " + origen + " ya fue retirado");
        }
        int total;
        int actual;
        do {
            actual = gramosMolidos.get();
            if (actual >= LIMITE_GRAMOS_LIMPIEZA) {
                throw new IllegalStateException("El molino de " + origen + " necesita limpieza");
            }
            total = actual + gramos;
        } while (!gramosMolidos.compareAndSet(actual, total));
        return String.format("Molino %s: %d g molienda %s (%s) · acumulado %d g",
                origen, gramos, molienda, molienda.obtenerUso(), total);
    }

    /**
     * Indica si se alcanzó el límite de gramos y hay que limpiar.
     *
     * @return {@code true} si necesita limpieza
     */
    public boolean necesitaLimpieza() {
        return gramosMolidos.get() >= LIMITE_GRAMOS_LIMPIEZA;
    }

    /** Limpia las fresas y reinicia el contador de gramos. */
    public void limpiar() {
        gramosMolidos.set(0);
    }

    /**
     * Indica si el molino ya se retiró del registro.
     *
     * @return {@code true} si está retirado
     */
    public boolean estaRetirado() {
        return retirado;
    }

    /**
     * Origen al que está dedicado el molino.
     *
     * @return clave del molino
     */
    public OrigenGrano obtenerOrigen() {
        return origen;
    }

    /**
     * Gramos molidos desde la última limpieza.
     *
     * @return gramos acumulados
     */
    public int obtenerGramosMolidos() {
        return gramosMolidos.get();
    }
}
