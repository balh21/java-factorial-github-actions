package edu.laboratorio.web;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FactorialApiTest {
    @Test
    void respondeFactorialValido() {
        // Objetivo: n válido devuelve 200 y el JSON esperado
        var r = FactorialApi.responder("5");
        assertEquals(200, r.codigo());
        assertEquals("{\"n\":5,\"factorial\":120}", r.json());
    }

    @Test
    void limiteSuperiorValidoEs20() {
        assertEquals(200, FactorialApi.responder("20").codigo());
        assertTrue(FactorialApi.responder("20").json().contains("2432902008176640000"));
    }

    @Test
    void limiteSuperiorMasUnoEsRechazado() {
        assertEquals(400, FactorialApi.responder("21").codigo());
    }

    @Test
    void negativoEsRechazado() {
        assertEquals(400, FactorialApi.responder("-1").codigo());
    }

    @Test
    void textoNoNumericoEsRechazado() {
        var r = FactorialApi.responder("abc");
        assertEquals(400, r.codigo());
        assertTrue(r.json().contains("entero"));
    }

    @Test
    void parametroFaltanteOVacioEsRechazado() {
        assertEquals(400, FactorialApi.responder(null).codigo());
        assertEquals(400, FactorialApi.responder("  ").codigo());
    }
}
