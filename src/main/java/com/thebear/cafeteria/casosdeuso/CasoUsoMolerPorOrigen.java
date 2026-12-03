package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.multiton.Molienda;
import com.thebear.cafeteria.multiton.MolinoCafe;
import com.thebear.cafeteria.multiton.OrigenGrano;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>CU-12 · Moler cada origen en su propio molino</b> (Multiton).
 *
 * <p>Varios baristas piden "el molino de Chiapas" y reciben el mismo; el de Veracruz es
 * otro. Un costal con un origen desconocido se rechaza, y al retirar un molino la siguiente
 * solicitud con esa clave recibe uno nuevo.</p>
 */
public class CasoUsoMolerPorOrigen implements CasoDeUso {

    /**
     * Crea el caso de uso.
     */
    public CasoUsoMolerPorOrigen() {
        // Sin estado inicial.
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerNombre() {
        return "CU-12 Moler cada origen en su propio molino";
    }

    /** {@inheritDoc} */
    @Override
    public String obtenerPatron() {
        return "Multiton";
    }

    /** {@inheritDoc} */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();
        // Apertura de la barra: el registro empieza vacío.
        MolinoCafe.retirarTodos();
        bitacora.add("Apertura: molinos en el registro: " + MolinoCafe.instanciasCreadas().size());

        // 1. Misma clave → misma instancia; clave distinta → instancia distinta.
        MolinoCafe deAna = MolinoCafe.para(OrigenGrano.CHIAPAS);
        MolinoCafe deLuis = MolinoCafe.paraCodigo("chiapas");
        MolinoCafe deSofia = MolinoCafe.para(OrigenGrano.VERACRUZ);
        bitacora.add("Ana: " + deAna.moler(18, Molienda.FINA));
        bitacora.add("Luis: " + deLuis.moler(30, Molienda.MEDIA));
        bitacora.add("Sofía: " + deSofia.moler(100, Molienda.GRUESA));
        bitacora.add("¿Ana y Luis usan el mismo molino de CHIAPAS? " + (deAna == deLuis ? "Sí" : "No"));
        bitacora.add("¿El de VERACRUZ es otro molino? " + (deAna != deSofia ? "Sí" : "No"));

        // 2. Clave desconocida o inválida: error definido, no se crea ningún molino.
        for (String etiqueta : List.of("Brasil", "  ")) {
            try {
                MolinoCafe.paraCodigo(etiqueta);
            } catch (IllegalArgumentException error) {
                bitacora.add("Costal \"" + etiqueta + "\" rechazado: " + error.getMessage());
            }
        }

        // 3. Ciclo de vida: se retira el molino de Veracruz y la siguiente solicitud recibe uno nuevo.
        MolinoCafe.retirar(OrigenGrano.VERACRUZ);
        MolinoCafe veracruzNuevo = MolinoCafe.para(OrigenGrano.VERACRUZ);
        bitacora.add("Se retira el molino de VERACRUZ; ¿el anterior puede moler? "
                + (deSofia.estaRetirado() ? "No" : "Sí") + " · ¿la nueva solicitud da otro molino? "
                + (veracruzNuevo != deSofia ? "Sí" : "No") + " (acumulado " + veracruzNuevo.obtenerGramosMolidos() + " g)");

        bitacora.add("Molinos en el registro: " + MolinoCafe.instanciasCreadas().keySet()
                + " (máximo posible: " + OrigenGrano.values().length + ")");
        return bitacora;
    }
}
