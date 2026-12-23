package com.barberia.dto;

import com.barberia.model.EstadoTurno;
import com.barberia.model.Turno;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO de SALIDA: un turno tal como lo recibe el navegador.
 * En vez de enviar los objetos Cliente, Barbero y Servicio completos,
 * enviamos solo lo que la pantalla necesita (nombres), en un JSON plano:
 *   { "id": 1, "cliente": "Mateo", "barbero": "Andrés", "horaInicio": "10:00:00", ... }
 */
public record TurnoResponse(
        Long id,
        String cliente,
        String telefono,
        Long barberoId,
        String barbero,
        String servicio,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        BigDecimal precio,
        EstadoTurno estado,
        String nota
) {
    /**
     * "Método fábrica": convierte una entidad Turno en este DTO.
     * Es static para poder usarlo así: TurnoResponse.desde(turno)
     * o en un stream: .map(TurnoResponse::desde)
     */
    public static TurnoResponse desde(Turno turno) {
        return new TurnoResponse(
                turno.getId(),
                turno.getCliente().getNombre(),
                turno.getCliente().getTelefono(),
                turno.getBarbero().getId(),
                turno.getBarbero().getNombre(),
                turno.getServicio().getNombre(),
                turno.getFecha(),
                turno.getHoraInicio(),
                turno.getHoraFin(),
                turno.getPrecio(),
                turno.getEstado(),
                turno.getNota());
    }
}
