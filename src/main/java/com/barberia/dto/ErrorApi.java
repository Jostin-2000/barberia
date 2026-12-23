package com.barberia.dto;

/**
 * DTO de SALIDA para los errores. Todos los errores tienen la misma forma:
 *   { "estado": 400, "mensaje": "Ese horario acaba de ser tomado" }
 * Así el JavaScript siempre sabe dónde leer el mensaje (datos.mensaje).
 * Se llama ErrorApi para no confundirse con la clase ErrorResponse que ya trae Spring.
 */
public record ErrorApi(int estado, String mensaje) {
}
