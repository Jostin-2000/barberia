package com.barberia.exception;

/**
 * ============================================================
 *  CAPA EXCEPTION (errores propios)
 * ============================================================
 * ¿Qué es?  Nuestras propias excepciones, con nombres que explican el problema.
 * ¿Para qué sirve?  Para que el service diga QUÉ salió mal ("no existe", "regla rota")
 *   y ManejadorErrores decida qué código HTTP responder (404, 400...).
 *
 * Extiende RuntimeException ("excepción no comprobada"): no obliga a poner try/catch
 * en cada método, y además hace que @Transactional deshaga los cambios (rollback).
 *
 * Esta se lanza cuando algo NO EXISTE (un barbero, un turno...). Termina en error 404.
 */
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje); // el mensaje se guarda y luego se lee con getMessage()
    }
}
