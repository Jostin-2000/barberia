package com.barberia.service;

import com.barberia.model.Turno;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CALCULADORA DE HORAS LIBRES: el "cerebro" de la agenda.
 *
 * Es una clase normal de Java (sin @Service) con un método static, porque solo hace
 * cálculos: no usa la base de datos ni otros beans. Gracias a eso se puede probar con
 * JUnit en milisegundos (ver CalculadoraHorariosTest).
 *
 * "final" + constructor privado = nadie puede crear objetos ni heredar de ella;
 * se usa directamente: CalculadoraHorarios.horasLibres(...)
 */
public final class CalculadoraHorarios {

    /** Cada cuántos minutos se ofrece una hora: 09:00, 09:15, 09:30... */
    public static final int INTERVALO_MINUTOS = 15;

    private CalculadoraHorarios() {
    }

    /**
     * Devuelve las horas en las que puede EMPEZAR un servicio sin chocar con otros turnos.
     *
     * Ejemplo: barbero de 09:00 a 11:00, servicio de 30 min, turno ocupado de 09:30 a 10:00
     *   09:00 -> termina 09:30 -> no choca          ✔
     *   09:15 -> termina 09:45 -> choca con 09:30   ✘
     *   09:30 y 09:45 -> chocan                     ✘
     *   10:00, 10:15, 10:30 -> libres               ✔
     *   10:45 -> terminaría 11:15, después del cierre ✘
     *
     * @param apertura  hora en que empieza a trabajar el barbero
     * @param cierre    hora en que termina (el servicio debe acabar a esa hora o antes)
     * @param duracion  minutos que dura el servicio
     * @param ocupados  turnos que ya tiene ese día (sin los cancelados)
     * @param despuesDe solo se ofrecen horas posteriores a esta (la hora actual si es hoy);
     *                  null = sin límite
     */
    public static List<LocalTime> horasLibres(LocalTime apertura, LocalTime cierre, int duracion,
                                              List<Turno> ocupados, LocalTime despuesDe) {
        List<LocalTime> libres = new ArrayList<>();
        LocalTime inicio = apertura;

        while (inicio.isBefore(cierre)) {
            LocalTime fin = inicio.plusMinutes(duracion);

            // Si el servicio termina después del cierre (o pasaría de medianoche), ya no cabe nada más
            if (fin.isAfter(cierre) || fin.isBefore(inicio)) {
                break;
            }

            // "final" porque una lambda solo puede usar variables que no cambian
            final LocalTime candidatoInicio = inicio;
            boolean yaPaso = despuesDe != null && !candidatoInicio.isAfter(despuesDe);
            // anyMatch = ¿ALGÚN turno ocupado se cruza con este horario?
            boolean choca = ocupados.stream().anyMatch(t -> t.seCruzaCon(candidatoInicio, fin));

            if (!yaPaso && !choca) {
                libres.add(candidatoInicio);
            }

            LocalTime siguiente = inicio.plusMinutes(INTERVALO_MINUTOS);
            if (siguiente.isBefore(inicio)) {
                break; // pasó de medianoche: evita un bucle infinito
            }
            inicio = siguiente;
        }
        return libres;
    }
}
