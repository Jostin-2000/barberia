package com.barberia.exception;

/**
 * Se lanza cuando se rompe una REGLA DEL NEGOCIO, aunque los datos tengan buen formato.
 * Ejemplos: "esa hora ya está ocupada", "los domingos está cerrado",
 * "un turno completado no se puede cancelar". Termina en error 400.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
