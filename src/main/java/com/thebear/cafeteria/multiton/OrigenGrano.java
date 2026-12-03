package com.thebear.cafeteria.multiton;

/**
 * Orígenes de grano que maneja la Cafetería The Bear.
 *
 * <p>Son las <b>claves</b> del multiton: existe exactamente un molino por
 * cada origen, para no mezclar sabores entre cafés.</p>
 */
public enum OrigenGrano {

    /** Café de altura de Chiapas: notas a chocolate. */
    CHIAPAS("chocolate y nuez"),

    /** Café de Veracruz: notas cítricas. */
    VERACRUZ("cítricos y caramelo"),

    /** Café de Oaxaca (Pluma): notas florales. */
    OAXACA("flores y miel"),

    /** Descafeinado: molino exclusivo para evitar rastros de cafeína. */
    DESCAFEINADO("cacao suave");

    /** Notas de cata del origen. */
    private final String notas;

    /**
     * Constructor del enum.
     *
     * @param notas notas de cata
     */
    OrigenGrano(String notas) {
        this.notas = notas;
    }

    /**
     * Notas de cata del origen.
     *
     * @return descripción de las notas
     */
    public String obtenerNotas() {
        return notas;
    }
}
