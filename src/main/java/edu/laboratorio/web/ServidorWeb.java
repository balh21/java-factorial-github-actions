package edu.laboratorio.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/** Servidor web mínimo (JDK) que sirve la página y la API del factorial. */
public final class ServidorWeb {

    private ServidorWeb() { }

    /** Crea el servidor (puerto 0 = cualquier puerto libre, útil en pruebas). */
    public static HttpServer crear(int puerto) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        servidor.createContext("/", ServidorWeb::pagina);
        servidor.createContext("/api/factorial", ServidorWeb::api);
        servidor.createContext("/salud", ex -> enviar(ex, 200, "application/json", "{\"estado\":\"ok\"}"));
        return servidor;
    }

    private static void pagina(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            enviar(ex, 404, "application/json", "{\"error\":\"No encontrado\"}");
            return;
        }
        try (InputStream in = ServidorWeb.class.getResourceAsStream("/static/index.html")) {
            enviar(ex, 200, "text/html; charset=utf-8", new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static void api(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            enviar(ex, 405, "application/json", "{\"error\":\"Método no permitido\"}");
            return;
        }
        FactorialApi.Respuesta r = FactorialApi.responder(parametroN(ex.getRequestURI().getRawQuery()));
        enviar(ex, r.codigo(), "application/json", r.json());
    }

    static String parametroN(String consulta) {
        if (consulta == null) {
            return null;
        }
        for (String par : consulta.split("&")) {
            if (par.startsWith("n=")) {
                return par.substring(2);
            }
        }
        return null;
    }

    private static void enviar(HttpExchange ex, int codigo, String tipo, String cuerpo) throws IOException {
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", tipo);
        ex.sendResponseHeaders(codigo, bytes.length);
        try (var salida = ex.getResponseBody()) {
            salida.write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {
        int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        crear(puerto).start();
        System.out.println("Servidor iniciado en http://localhost:" + puerto);
    }
}
