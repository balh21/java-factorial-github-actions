package edu.laboratorio.web;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

/** Prueba de integración: levanta el servidor real en un puerto libre. */
public class ServidorWebTest {
    private static HttpServer servidor;
    private static String base;
    private static final HttpClient CLIENTE = HttpClient.newHttpClient();

    @BeforeAll
    static void iniciar() throws Exception {
        servidor = ServidorWeb.crear(0);
        servidor.start();
        base = "http://localhost:" + servidor.getAddress().getPort();
    }

    @AfterAll
    static void detener() {
        servidor.stop(0);
    }

    private static HttpResponse<String> get(String ruta) throws Exception {
        return CLIENTE.send(HttpRequest.newBuilder(URI.create(base + ruta)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void saludResponde200() throws Exception {
        var r = get("/salud");
        assertEquals(200, r.statusCode());
        assertEquals("{\"estado\":\"ok\"}", r.body());
    }

    @Test
    void paginaPrincipalSeSirve() throws Exception {
        var r = get("/");
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("Calculadora de factorial"));
    }

    @Test
    void apiCalculaFactorial() throws Exception {
        var r = get("/api/factorial?n=7");
        assertEquals(200, r.statusCode());
        assertEquals("{\"n\":7,\"factorial\":5040}", r.body());
    }

    @Test
    void apiRechazaValorInvalido() throws Exception {
        assertEquals(400, get("/api/factorial?n=99").statusCode());
    }

    @Test
    void rutaInexistenteDevuelve404() throws Exception {
        assertEquals(404, get("/nada").statusCode());
    }

    @Test
    void apiSoloAceptaGet() throws Exception {
        var req = HttpRequest.newBuilder(URI.create(base + "/api/factorial?n=3"))
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        assertEquals(405, CLIENTE.send(req, HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    @Test
    void parametroNSeExtraeDeLaConsulta() {
        assertEquals("5", ServidorWeb.parametroN("a=1&n=5"));
        assertNull(ServidorWeb.parametroN("a=1"));
        assertNull(ServidorWeb.parametroN(null));
    }
}
