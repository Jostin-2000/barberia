package com.barberia.repository;

import com.barberia.model.EstadoTurno;
import com.barberia.model.Turno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository de turnos. Aquí están las consultas más importantes del sistema.
 * Cómo se lee un nombre largo, palabra por palabra:
 *   findBy | BarberoId | And | Fecha | And | EstadoNot
 *   SELECT ... WHERE barbero_id = ? AND fecha = ? AND estado <> ?
 * "BarberoId" navega por la relación: turno.barbero.id
 */
public interface TurnoRepository extends JpaRepository<Turno, Long> {

    /**
     * Turnos de un barbero en un día, EXCEPTO los de cierto estado.
     * Se llama con CANCELADO: un turno cancelado ya no ocupa la hora.
     * Lo usa el service para saber qué horas están ocupadas.
     */
    List<Turno> findByBarberoIdAndFechaAndEstadoNot(Long barberoId, LocalDate fecha, EstadoTurno estado);

    /** Todos los turnos de un día, ordenados por hora (para la agenda). */
    List<Turno> findByFechaOrderByHoraInicioAsc(LocalDate fecha);

    /**
     * Turnos de un cliente (por teléfono) desde una fecha y con cierto estado.
     * "ClienteTelefono" navega por la relación: turno.cliente.telefono
     * "FechaGreaterThanEqual" = fecha >= ?
     * Ordena por fecha y luego por hora.
     */
    List<Turno> findByClienteTelefonoAndFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraInicioAsc(
            String telefono, LocalDate desde, EstadoTurno estado);
}
