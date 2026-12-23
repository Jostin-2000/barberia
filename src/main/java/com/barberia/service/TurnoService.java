package com.barberia.service;

import com.barberia.dto.AgendaResponse;
import com.barberia.dto.TurnoRequest;
import com.barberia.dto.TurnoResponse;
import com.barberia.exception.NoEncontradoException;
import com.barberia.exception.ReglaNegocioException;
import com.barberia.model.Barbero;
import com.barberia.model.Cliente;
import com.barberia.model.EstadoTurno;
import com.barberia.model.Servicio;
import com.barberia.model.Turno;
import com.barberia.repository.BarberoRepository;
import com.barberia.repository.ClienteRepository;
import com.barberia.repository.ServicioRepository;
import com.barberia.repository.TurnoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * SERVICE PRINCIPAL: todas las reglas de los turnos.
 *  - Calcular las horas libres de un barbero.
 *  - Reservar sin que se crucen dos turnos.
 *  - Cambiar el estado (completar, cancelar, no asistió).
 *  - Armar la agenda del día y los turnos de un cliente.
 */
@Service
public class TurnoService {

    /** Hasta cuántos días adelante se puede reservar. */
    public static final int DIAS_MAXIMOS = 14;

    /** Día en que la barbería está cerrada. */
    public static final DayOfWeek DIA_CERRADO = DayOfWeek.SUNDAY;

    // Formato para mostrar horas en los mensajes: "09:30"
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final TurnoRepository turnoRepository;
    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final ClienteRepository clienteRepository;

    public TurnoService(TurnoRepository turnoRepository, BarberoRepository barberoRepository,
                        ServicioRepository servicioRepository, ClienteRepository clienteRepository) {
        this.turnoRepository = turnoRepository;
        this.barberoRepository = barberoRepository;
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
    }

    // =====================================================================
    // HORAS LIBRES
    // =====================================================================

    /**
     * Horas en las que el cliente puede empezar el servicio elegido con ese barbero ese día.
     * Pasos: validar la fecha -> traer los turnos ocupados -> calcular con CalculadoraHorarios.
     */
    @Transactional(readOnly = true)
    public List<LocalTime> horasLibres(Long barberoId, Long servicioId, LocalDate fecha) {
        Barbero barbero = buscarBarberoActivo(barberoId);
        Servicio servicio = buscarServicioActivo(servicioId);
        validarFecha(fecha);

        List<Turno> ocupados = turnoRepository
                .findByBarberoIdAndFechaAndEstadoNot(barberoId, fecha, EstadoTurno.CANCELADO);

        // Si es hoy, no se ofrecen horas que ya pasaron
        LocalTime despuesDe = fecha.equals(LocalDate.now()) ? LocalTime.now() : null;

        return CalculadoraHorarios.horasLibres(barbero.getHoraInicio(), barbero.getHoraFin(),
                servicio.getDuracionMinutos(), ocupados, despuesDe);
    }

    // =====================================================================
    // RESERVAR
    // =====================================================================

    /**
     * Reserva un turno. Revisa TODO otra vez en el servidor, aunque la página ya haya
     * mostrado solo horas libres: nunca se confía en lo que envía el navegador
     * (alguien podría enviar una petición "a mano" con otra hora).
     */
    @Transactional
    public TurnoResponse reservar(TurnoRequest datos) {
        // 1. Bloquea al barbero hasta terminar (ver BarberoRepository.bloquearPorId).
        //    Así dos reservas simultáneas con el mismo barbero se hacen una después de otra.
        Barbero barbero = barberoRepository.bloquearPorId(datos.barberoId())
                .orElseThrow(() -> new NoEncontradoException("No existe el barbero " + datos.barberoId()));
        if (!barbero.isActivo()) {
            throw new ReglaNegocioException(barbero.getNombre() + " no está atendiendo");
        }
        Servicio servicio = buscarServicioActivo(datos.servicioId());

        // 2. Fecha permitida
        validarFecha(datos.fecha());

        // 3. Dentro del horario del barbero
        LocalTime inicio = datos.horaInicio();
        LocalTime fin = inicio.plusMinutes(servicio.getDuracionMinutos());
        if (inicio.isBefore(barbero.getHoraInicio()) || fin.isAfter(barbero.getHoraFin()) || fin.isBefore(inicio)) {
            throw new ReglaNegocioException(barbero.getNombre() + " atiende de "
                    + barbero.getHoraInicio().format(HORA) + " a " + barbero.getHoraFin().format(HORA));
        }

        // 4. Que no sea una hora que ya pasó
        if (datos.fecha().equals(LocalDate.now()) && !inicio.isAfter(LocalTime.now())) {
            throw new ReglaNegocioException("Esa hora ya pasó. Elige una más tarde");
        }

        // 5. Que no se cruce con otro turno del barbero
        boolean ocupado = turnoRepository
                .findByBarberoIdAndFechaAndEstadoNot(barbero.getId(), datos.fecha(), EstadoTurno.CANCELADO)
                .stream()
                .anyMatch(t -> t.seCruzaCon(inicio, fin));
        if (ocupado) {
            throw new ReglaNegocioException("Ese horario acaba de ser tomado. Elige otra hora");
        }

        // 6. Busca al cliente por teléfono; si no existe, lo crea (orElseGet)
        String nombre = datos.nombreCliente().trim();
        Cliente cliente = clienteRepository.findByTelefono(datos.telefono())
                .orElseGet(() -> clienteRepository.save(new Cliente(nombre, datos.telefono())));
        cliente.actualizarNombre(nombre);

        // 7. Guarda el turno (Turno calcula la hora de fin y copia el precio)
        Turno turno = turnoRepository.save(
                new Turno(cliente, barbero, servicio, datos.fecha(), inicio, limpiar(datos.nota())));
        return TurnoResponse.desde(turno);
    }

    // =====================================================================
    // CAMBIOS DE ESTADO
    // =====================================================================

    /** Lo usa el personal desde la agenda: completar, cancelar o marcar "no asistió". */
    @Transactional
    public TurnoResponse cambiarEstado(Long id, EstadoTurno nuevo) {
        Turno turno = buscarTurno(id);
        if (!turno.getEstado().puedeCambiarA(nuevo)) {
            throw new ReglaNegocioException("Un turno " + turno.getEstado() + " no puede pasar a " + nuevo);
        }
        turno.setEstado(nuevo); // dirty checking: se guarda solo al terminar
        return TurnoResponse.desde(turno);
    }

    /**
     * Lo usa el CLIENTE desde la página de reservas. Para evitar que cualquiera cancele
     * turnos ajenos, debe enviar el mismo teléfono con el que reservó.
     */
    @Transactional
    public TurnoResponse cancelarPorCliente(Long id, String telefono) {
        Turno turno = buscarTurno(id);
        if (!turno.getCliente().getTelefono().equals(telefono)) {
            throw new ReglaNegocioException("Ese turno no corresponde a este teléfono");
        }
        if (turno.getEstado() != EstadoTurno.RESERVADO) {
            throw new ReglaNegocioException("Este turno ya no se puede cancelar");
        }
        if (!LocalDateTime.of(turno.getFecha(), turno.getHoraInicio()).isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("El turno ya empezó; comunícate con la barbería");
        }
        turno.setEstado(EstadoTurno.CANCELADO);
        return TurnoResponse.desde(turno);
    }

    // =====================================================================
    // CONSULTAS
    // =====================================================================

    /** Agenda de un día con sus totales. */
    @Transactional(readOnly = true)
    public AgendaResponse agenda(LocalDate fecha) {
        List<Turno> turnos = turnoRepository.findByFechaOrderByHoraInicioAsc(fecha);

        // Contamos con streams: filter se queda con los que cumplen la condición, count los cuenta
        long reservados = turnos.stream().filter(t -> t.getEstado() == EstadoTurno.RESERVADO).count();
        long completados = turnos.stream().filter(t -> t.getEstado() == EstadoTurno.COMPLETADO).count();
        long cancelados = turnos.size() - reservados - completados;

        // map toma el precio de cada turno y reduce los suma empezando en 0
        BigDecimal ingresos = turnos.stream()
                .filter(t -> t.getEstado() == EstadoTurno.COMPLETADO)
                .map(Turno::getPrecio)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AgendaResponse(fecha, reservados, completados, cancelados, ingresos,
                turnos.stream().map(TurnoResponse::desde).toList());
    }

    /** Próximos turnos reservados de un cliente (para "¿Ya tienes turno?"). */
    @Transactional(readOnly = true)
    public List<TurnoResponse> turnosDeCliente(String telefono) {
        if (telefono == null || !telefono.matches("\\d{10}")) {
            throw new ReglaNegocioException("El teléfono debe tener 10 números");
        }
        return turnoRepository
                .findByClienteTelefonoAndFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraInicioAsc(
                        telefono, LocalDate.now(), EstadoTurno.RESERVADO)
                .stream()
                .map(TurnoResponse::desde)
                .toList();
    }

    // =====================================================================
    // MÉTODOS DE APOYO (private: solo se usan dentro de esta clase)
    // =====================================================================

    /** Reglas de la fecha: no pasada, no domingo y máximo DIAS_MAXIMOS días adelante. */
    private void validarFecha(LocalDate fecha) {
        LocalDate hoy = LocalDate.now();
        if (fecha.isBefore(hoy)) {
            throw new ReglaNegocioException("La fecha no puede ser pasada");
        }
        if (fecha.isAfter(hoy.plusDays(DIAS_MAXIMOS))) {
            throw new ReglaNegocioException("Solo se puede reservar hasta " + DIAS_MAXIMOS + " días adelante");
        }
        if (fecha.getDayOfWeek() == DIA_CERRADO) {
            throw new ReglaNegocioException("Los domingos la barbería está cerrada");
        }
    }

    private Barbero buscarBarberoActivo(Long id) {
        Barbero barbero = barberoRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el barbero " + id));
        if (!barbero.isActivo()) {
            throw new ReglaNegocioException(barbero.getNombre() + " no está atendiendo");
        }
        return barbero;
    }

    private Servicio buscarServicioActivo(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el servicio " + id));
        if (!servicio.isActivo()) {
            throw new ReglaNegocioException("El servicio " + servicio.getNombre() + " ya no está disponible");
        }
        return servicio;
    }

    private Turno buscarTurno(Long id) {
        return turnoRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el turno " + id));
    }

    private static String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
