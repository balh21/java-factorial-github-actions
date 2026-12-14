package edu.laboratorio.web;

import edu.laboratorio.Factorial;

/** Lógica de la API: convierte el parámetro recibido en una respuesta JSON (sin depender del servidor HTTP). */
public final class FactorialApi {

    /** Respuesta con código HTTP y cuerpo JSON. */
    public record Respuesta(int codigo, String json) { }

    private FactorialApi() { }

    public static Respuesta responder(String parametro) {
        if (parametro == null || parametro.isBlank()) {
            return error(400, "Falta el parámetro n");
        }
        int n;
        try {
            n = Integer.parseInt(parametro.trim());
        } catch (NumberFormatException e) {
            return error(400, "n debe ser un número entero");
        }
        try {
            long resultado = Factorial.calcular(n);
            return new Respuesta(200, "{\"n\":" + n + ",\"factorial\":" + resultado + "}");
        } catch (IllegalArgumentException e) {
            return error(400, e.getMessage());
        }
    }

    private static Respuesta error(int codigo, String mensaje) {
        return new Respuesta(codigo, "{\"error\":\"" + mensaje.replace("\"", "'") + "\"}");
    }
}
