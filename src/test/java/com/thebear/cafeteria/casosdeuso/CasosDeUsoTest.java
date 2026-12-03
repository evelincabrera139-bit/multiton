package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-12 (Multiton): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón y produce bitácora. */
    @Test
    public void elCasoDeUsoSeEjecuta() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Multiton", casos.get(0).obtenerPatron());
        assertFalse(casos.get(0).ejecutar().isEmpty());
    }

    /** Comparte el molino por clave, rechaza claves inválidas y renueva el molino retirado. */
    @Test
    public void unMolinoPorOrigenConCicloDeVida() {
        String bitacora = String.join("\n", new CasoUsoMolerPorOrigen().ejecutar());
        assertTrue(bitacora.contains("Apertura: molinos en el registro: 0"));
        assertTrue(bitacora.contains("acumulado 48 g"));
        assertTrue(bitacora.contains("¿Ana y Luis usan el mismo molino de CHIAPAS? Sí"));
        assertTrue(bitacora.contains("¿El de VERACRUZ es otro molino? Sí"));
        assertTrue(bitacora.contains("Costal \"Brasil\" rechazado: Origen de grano desconocido: Brasil"));
        assertTrue(bitacora.contains("¿el anterior puede moler? No · ¿la nueva solicitud da otro molino? Sí (acumulado 0 g)"));
        assertTrue(bitacora.contains("Molinos en el registro: [CHIAPAS, VERACRUZ] (máximo posible: 4)"));
    }
}
