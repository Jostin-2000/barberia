package com.barberia.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO de SALIDA para la página de agenda: los turnos de un día y sus totales,
 * todo en una sola respuesta (así el navegador hace una sola petición).
 */
public record AgendaResponse(
        LocalDate fecha,
        long reservados,          // pendientes de atender
        long completados,
        long cancelados,          // incluye "no asistió"
        BigDecimal ingresos,      // suma de los turnos completados
        List<TurnoResponse> turnos
) {
}
