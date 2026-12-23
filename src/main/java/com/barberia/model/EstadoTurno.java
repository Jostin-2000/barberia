package com.barberia.model;

/**
 * ============================================================
 *  CAPA MODEL (o "entidades")
 * ============================================================
 * ¿Qué es?  Las clases que representan los datos del negocio: barbero, servicio,
 *           cliente y turno. Casi todas se convierten en una TABLA de PostgreSQL.
 * ¿Para qué sirve?  Para que trabajemos con objetos Java (turno.getFecha()) en lugar
 *           de escribir SQL a mano. Hibernate traduce los objetos a filas y al revés.
 *
 * Este archivo es un ENUM: una lista cerrada de valores posibles.
 * Se usa para el estado de un turno, así nunca puede tener un valor inventado
 * como "reservadoo" (con un String sí podría pasar).
 */
public enum EstadoTurno {

    RESERVADO,   // el cliente apartó la hora y todavía no la atienden
    COMPLETADO,  // se atendió y se cobró
    CANCELADO,   // se anuló: esa hora queda libre otra vez
    NO_ASISTIO;  // el cliente no llegó

    /**
     * Regla de negocio: solo un turno RESERVADO puede cambiar de estado.
     * Un turno completado o cancelado ya está cerrado y no se reabre.
     *
     * @param nuevo el estado al que se quiere pasar
     * @return true si el cambio está permitido
     */
    public boolean puedeCambiarA(EstadoTurno nuevo) {
        return this == RESERVADO && nuevo != RESERVADO;
    }
}
