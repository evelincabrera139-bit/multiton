package com.thebear.cafeteria.multiton;

/**
 * Grados de molienda según el método de preparación.
 */
public enum Molienda {

    /** Fina, para espresso. */
    FINA("espresso"),

    /** Media, para métodos de filtro (V60, Chemex). */
    MEDIA("filtrado"),

    /** Gruesa, para prensa francesa y cold brew. */
    GRUESA("prensa francesa / cold brew");

    /** Método para el que se recomienda. */
    private final String uso;

    /**
     * Constructor del enum.
     *
     * @param uso método recomendado
     */
    Molienda(String uso) {
        this.uso = uso;
    }

    /**
     * Método para el que se recomienda esta molienda.
     *
     * @return descripción del uso
     */
    public String obtenerUso() {
        return uso;
    }
}
