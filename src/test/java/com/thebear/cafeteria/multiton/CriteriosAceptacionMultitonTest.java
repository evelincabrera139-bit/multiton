package com.thebear.cafeteria.multiton;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Multiton (extendido).
 *
 * <ul>
 *   <li><b>CA1</b>: un registro asocia cada clave válida con una instancia única.</li>
 *   <li><b>CA2</b>: misma clave → misma instancia; claves diferentes → instancias distintas.</li>
 *   <li><b>CA3</b>: comportamiento definido para clave desconocida o inválida y ciclo de vida
 *       controlado de las instancias.</li>
 *   <li><b>CA4</b>: el README contrasta Multiton con Singleton y explica cuándo conviene.</li>
 * </ul>
 *
 * <p>El registro es estático, así que cada prueba empieza y termina con el registro vacío.</p>
 */
public class CriteriosAceptacionMultitonTest {

    /**
     * Crea una instancia de la clase de pruebas.
     */
    public CriteriosAceptacionMultitonTest() {
        // El estado se prepara en vaciarRegistro().
    }

    /** Deja el registro vacío antes y después de cada prueba (aislamiento). */
    @Before
    @After
    public void vaciarRegistro() {
        MolinoCafe.retirarTodos();
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: el registro empieza vacío y asocia cada clave pedida con su instancia. */
    @Test
    public void ca1_elRegistroAsociaClaveConInstancia() {
        assertTrue(MolinoCafe.instanciasCreadas().isEmpty());
        MolinoCafe chiapas = MolinoCafe.para(OrigenGrano.CHIAPAS);
        MolinoCafe oaxaca = MolinoCafe.para(OrigenGrano.OAXACA);
        Map<OrigenGrano, MolinoCafe> registro = MolinoCafe.instanciasCreadas();
        assertEquals(2, registro.size());
        assertSame(chiapas, registro.get(OrigenGrano.CHIAPAS));
        assertSame(oaxaca, registro.get(OrigenGrano.OAXACA));
        assertEquals(OrigenGrano.CHIAPAS, chiapas.obtenerOrigen());
    }

    /** CA1: como máximo hay una instancia por clave válida (las claves son un enum). */
    @Test
    public void ca1_unaInstanciaPorCadaClaveValida() {
        for (int vuelta = 0; vuelta < 3; vuelta++) {
            for (OrigenGrano origen : OrigenGrano.values()) {
                MolinoCafe.para(origen);
            }
        }
        assertEquals(OrigenGrano.values().length, MolinoCafe.instanciasCreadas().size());
    }

    /** CA1: el registro no se puede modificar desde fuera ni crear instancias con new. */
    @Test
    public void ca1_elRegistroEstaProtegido() {
        MolinoCafe.para(OrigenGrano.CHIAPAS);
        assertThrows(UnsupportedOperationException.class, () -> MolinoCafe.instanciasCreadas().clear());
        for (Constructor<?> constructor : MolinoCafe.class.getDeclaredConstructors()) {
            assertTrue("El constructor debe ser privado", Modifier.isPrivate(constructor.getModifiers()));
        }
        assertTrue(Modifier.isFinal(MolinoCafe.class.getModifiers()));
    }

    // ---------------------------------------------------------------- CA2

    /** CA2: dos solicitudes con la misma clave devuelven la misma instancia y comparten estado. */
    @Test
    public void ca2_mismaClaveMismaInstancia() {
        MolinoCafe deAna = MolinoCafe.para(OrigenGrano.CHIAPAS);
        MolinoCafe deLuis = MolinoCafe.para(OrigenGrano.CHIAPAS);
        assertSame(deAna, deLuis);
        deAna.moler(18, Molienda.FINA);
        deLuis.moler(30, Molienda.MEDIA);
        assertEquals(48, deAna.obtenerGramosMolidos());
    }

    /** CA2: la clave en texto y la clave enum llegan a la misma instancia. */
    @Test
    public void ca2_textoYEnumDanLaMismaInstancia() {
        assertSame(MolinoCafe.para(OrigenGrano.VERACRUZ), MolinoCafe.paraCodigo("  veracruz "));
        assertSame(MolinoCafe.para(OrigenGrano.OAXACA), MolinoCafe.paraCodigo("Oaxaca"));
        assertSame(MolinoCafe.para(OrigenGrano.DESCAFEINADO), MolinoCafe.paraCodigo("descafeinado"));
    }

    /** CA2: claves diferentes devuelven instancias distintas, con estado independiente. */
    @Test
    public void ca2_clavesDiferentesInstanciasDistintas() {
        Set<MolinoCafe> distintas = Collections.newSetFromMap(new IdentityHashMap<>());
        for (OrigenGrano origen : OrigenGrano.values()) {
            distintas.add(MolinoCafe.para(origen));
        }
        assertEquals(OrigenGrano.values().length, distintas.size());
        MolinoCafe.para(OrigenGrano.CHIAPAS).moler(100, Molienda.MEDIA);
        assertEquals(0, MolinoCafe.para(OrigenGrano.VERACRUZ).obtenerGramosMolidos());
    }

    /**
     * CA2: con 32 hilos pidiendo a la vez cada clave, sigue habiendo una sola instancia por clave.
     *
     * @throws Exception si falla la espera de los hilos
     */
    @Test
    public void ca2_unicidadConSolicitudesSimultaneas() throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(32);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<MolinoCafe>> resultados = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            OrigenGrano origen = OrigenGrano.values()[i % OrigenGrano.values().length];
            resultados.add(hilos.submit(() -> {
                salida.await();
                return MolinoCafe.para(origen);
            }));
        }
        salida.countDown();
        Set<MolinoCafe> distintas = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Future<MolinoCafe> resultado : resultados) {
            distintas.add(resultado.get(10, TimeUnit.SECONDS));
        }
        hilos.shutdown();
        assertTrue(hilos.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(OrigenGrano.values().length, distintas.size());
    }

    // ---------------------------------------------------------------- CA3

    /** CA3: una clave desconocida lanza un error definido y no crea ninguna instancia. */
    @Test
    public void ca3_claveDesconocidaLanzaErrorDefinido() {
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> MolinoCafe.paraCodigo("Brasil"));
        assertEquals("Origen de grano desconocido: Brasil (válidos: CHIAPAS, VERACRUZ, OAXACA, DESCAFEINADO)",
                error.getMessage());
        assertTrue(MolinoCafe.instanciasCreadas().isEmpty());
    }

    /** CA3: claves nulas o vacías también tienen un error definido. */
    @Test
    public void ca3_claveInvalidaLanzaErrorDefinido() {
        for (String etiqueta : new String[] {null, "", "   "}) {
            assertEquals("La etiqueta del costal no indica el origen",
                    assertThrows(IllegalArgumentException.class, () -> MolinoCafe.paraCodigo(etiqueta)).getMessage());
        }
        assertEquals("Se debe indicar el origen del grano",
                assertThrows(IllegalArgumentException.class, () -> MolinoCafe.para(null)).getMessage());
        assertThrows(IllegalArgumentException.class, () -> MolinoCafe.retirar(null));
        assertTrue(MolinoCafe.instanciasCreadas().isEmpty());
    }

    /** CA3: la instancia se crea de forma perezosa, en la primera solicitud de su clave. */
    @Test
    public void ca3_cicloDeVidaCreacionPerezosa() {
        assertFalse(MolinoCafe.instanciasCreadas().containsKey(OrigenGrano.OAXACA));
        MolinoCafe.para(OrigenGrano.OAXACA);
        assertTrue(MolinoCafe.instanciasCreadas().containsKey(OrigenGrano.OAXACA));
        assertEquals(1, MolinoCafe.instanciasCreadas().size());
    }

    /** CA3: retirar una clave la saca del registro, inhabilita la instancia y la siguiente solicitud crea otra. */
    @Test
    public void ca3_cicloDeVidaRetiroYRenovacion() {
        MolinoCafe anterior = MolinoCafe.para(OrigenGrano.VERACRUZ);
        anterior.moler(100, Molienda.GRUESA);
        assertTrue(MolinoCafe.retirar(OrigenGrano.VERACRUZ));
        assertTrue(anterior.estaRetirado());
        assertEquals("El molino de VERACRUZ ya fue retirado",
                assertThrows(IllegalStateException.class, () -> anterior.moler(10, Molienda.FINA)).getMessage());
        assertFalse("Retirar dos veces no hace nada", MolinoCafe.retirar(OrigenGrano.VERACRUZ));
        MolinoCafe nuevo = MolinoCafe.para(OrigenGrano.VERACRUZ);
        assertNotSame(anterior, nuevo);
        assertEquals(0, nuevo.obtenerGramosMolidos());
        assertSame(nuevo, MolinoCafe.para(OrigenGrano.VERACRUZ));
    }

    /** CA3: retirar todos vacía el registro (cierre de la barra) y no afecta claves no creadas. */
    @Test
    public void ca3_cicloDeVidaCierre() {
        MolinoCafe chiapas = MolinoCafe.para(OrigenGrano.CHIAPAS);
        MolinoCafe.para(OrigenGrano.OAXACA);
        assertEquals(2, MolinoCafe.retirarTodos());
        assertTrue(MolinoCafe.instanciasCreadas().isEmpty());
        assertTrue(chiapas.estaRetirado());
        assertEquals(0, MolinoCafe.retirarTodos());
    }

    /** CA3: el molino conserva sus reglas de uso (gramos válidos y límite de limpieza). */
    @Test
    public void ca3_reglasDeUsoDeLaInstancia() {
        MolinoCafe molino = MolinoCafe.para(OrigenGrano.CHIAPAS);
        assertThrows(IllegalArgumentException.class, () -> molino.moler(0, Molienda.FINA));
        molino.moler(MolinoCafe.LIMITE_GRAMOS_LIMPIEZA, Molienda.MEDIA);
        assertTrue(molino.necesitaLimpieza());
        assertThrows(IllegalStateException.class, () -> molino.moler(1, Molienda.FINA));
        molino.limpiar();
        assertFalse(molino.necesitaLimpieza());
        Set<String> usos = new HashSet<>();
        for (Molienda molienda : Molienda.values()) {
            usos.add(molienda.obtenerUso());
        }
        assertEquals(3, usos.size());
    }

    // ---------------------------------------------------------------- CA4

    /**
     * CA4: el README contrasta Multiton con Singleton y explica cuándo conviene una instancia por clave.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca4_elReadmeContrastaConSingletonYExplicaCuando() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Clave desconocida o inválida"));
        assertTrue(readme.contains("## 4. Ciclo de vida de las instancias"));
        assertTrue(readme.contains("## 5. Multiton frente a Singleton"));
        assertTrue(readme.contains("## 6. ¿Cuándo conviene una instancia por clave?"));
    }
}
