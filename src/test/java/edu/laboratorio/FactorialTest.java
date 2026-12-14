package edu.laboratorio;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FactorialTest {
    @Test
    void pruebaFactorialDeCero() {
        assertEquals(1, Factorial.calcular(0));
    }

    @Test
    void pruebaFactorialDeUno() {
        assertEquals(1, Factorial.calcular(1));
    }

    @Test
    void pruebaFactorialDeTres() {
        assertEquals(6, Factorial.calcular(3));
    }

    @Test
    void pruebaFactorialDeCinco() {
        assertEquals(120, Factorial.calcular(5));
    }

    @Test
    void pruebaFactorialDeSiete() {
        assertEquals(5040, Factorial.calcular(7));
    }

    @Test
    void pruebaNumeroNegativo() {
        assertThrows(IllegalArgumentException.class, () -> Factorial.calcular(-3));
    }

    @Test
    void pruebaLimiteSuperiorValidoEsVeinte() {
        // Objetivo: 20! es el mayor factorial exacto en long
        assertEquals(2432902008176640000L, Factorial.calcular(20));
    }

    @Test
    void pruebaLimiteSuperiorMasUnoLanzaExcepcion() {
        // Objetivo: 21! desborda long y debe rechazarse
        assertThrows(IllegalArgumentException.class, () -> Factorial.calcular(21));
    }

    @Test
    void pruebaMensajeDeErrorEsClaro() {
        var e = assertThrows(IllegalArgumentException.class, () -> Factorial.calcular(-1));
        assertTrue(e.getMessage().contains("entre 0 y 20"));
    }
}
