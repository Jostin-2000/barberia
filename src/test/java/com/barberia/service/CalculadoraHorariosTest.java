package com.barberia.service;

import com.barberia.model.EstadoTurno;
import com.barberia.model.Servicio;
import com.barberia.model.Turno;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PRUEBAS UNITARIAS con JUnit 5.
 * ¿Para qué sirven?  Comprueban solas que las reglas funcionan. Si mañana alguien cambia
 * la calculadora y la daña, estas pruebas fallan y avisan antes de que llegue a los clientes.
 * No necesitan base de datos ni servidor: se ejecutan en milisegundos.
 *
 * @Test marca cada método como una prueba. assertEquals(esperado, real) falla si no coinciden.
 */
class CalculadoraHorariosTest {

    private final Servicio corte = new Servicio("Corte", 30, new BigDecimal("6.00"), null);

    /** Crea un turno ocupado (cliente y barbero no importan para el cálculo). */
    private Turno turnoA(int hora, int minuto) {
        return new Turno(null, null, corte, LocalDate.of(2026, 1, 5), LocalTime.of(hora, minuto), null);
    }

    @Test
    void sinTurnosOfreceTodasLasHorasQueCaben() {
        // De 09:00 a 10:00 con servicio de 30 min: 09:00, 09:15, 09:30 (09:45 terminaría 10:15)
        List<LocalTime> libres = CalculadoraHorarios.horasLibres(
                LocalTime.of(9, 0), LocalTime.of(10, 0), 30, List.of(), null);

        assertEquals(List.of(LocalTime.of(9, 0), LocalTime.of(9, 15), LocalTime.of(9, 30)), libres);
    }

    @Test
    void noOfreceHorasQueChocanConUnTurno() {
        // Ocupado de 09:30 a 10:00
        List<LocalTime> libres = CalculadoraHorarios.horasLibres(
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30, List.of(turnoA(9, 30)), null);

        assertTrue(libres.contains(LocalTime.of(9, 0)));    // termina 09:30 justo cuando empieza el otro
        assertFalse(libres.contains(LocalTime.of(9, 15)));  // se cruza
        assertFalse(libres.contains(LocalTime.of(9, 45)));  // se cruza
        assertTrue(libres.contains(LocalTime.of(10, 0)));   // empieza justo cuando el otro termina
    }

    @Test
    void siEsHoyNoOfreceHorasPasadas() {
        List<LocalTime> libres = CalculadoraHorarios.horasLibres(
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30, List.of(), LocalTime.of(9, 50));

        assertEquals(LocalTime.of(10, 0), libres.get(0));
    }

    @Test
    void soloUnTurnoReservadoPuedeCambiarDeEstado() {
        assertTrue(EstadoTurno.RESERVADO.puedeCambiarA(EstadoTurno.COMPLETADO));
        assertFalse(EstadoTurno.COMPLETADO.puedeCambiarA(EstadoTurno.CANCELADO));
        assertFalse(EstadoTurno.CANCELADO.puedeCambiarA(EstadoTurno.RESERVADO));
    }
}
