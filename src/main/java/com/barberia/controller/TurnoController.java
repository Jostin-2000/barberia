package com.barberia.controller;

import com.barberia.dto.AgendaResponse;
import com.barberia.dto.TurnoRequest;
import com.barberia.dto.TurnoResponse;
import com.barberia.model.EstadoTurno;
import com.barberia.service.TurnoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * ============================================================
 *  CAPA CONTROLLER
 * ============================================================
 * ¿Qué es?  La "puerta de entrada" del servidor: recibe las peticiones HTTP
 *           que hace el JavaScript (fetch) y devuelve JSON.
 * ¿Para qué sirve?  Conecta una URL con un método Java. NO tiene reglas de negocio:
 *           recibe los datos, llama al service y devuelve lo que este responde.
 *
 * @RestController  = @Controller + @ResponseBody: lo que devuelve cada método
 *                    se convierte automáticamente en JSON.
 * @RequestMapping  = prefijo común de todas las URLs de esta clase.
 *
 * Verbos HTTP: GET = consultar, POST = crear, PUT = reemplazar/editar, PATCH = cambiar una parte.
 *
 * URLs de esta clase:
 *   GET   /api/turnos/horas-libres?barberoId=1&servicioId=2&fecha=2026-12-23
 *   POST  /api/turnos                                   -> reservar
 *   GET   /api/turnos/agenda?fecha=2026-12-23           -> agenda del día
 *   GET   /api/turnos/cliente?telefono=0991112233       -> turnos de un cliente
 *   PATCH /api/turnos/{id}/estado?nuevo=COMPLETADO      -> lo usa el personal
 *   PATCH /api/turnos/{id}/cancelar?telefono=0991112233 -> lo usa el cliente
 */
@RestController
@RequestMapping("/api/turnos")
public class TurnoController {

    private final TurnoService turnoService;

    public TurnoController(TurnoService turnoService) {
        this.turnoService = turnoService;
    }

    /**
     * @RequestParam lee un parámetro de la URL (lo que va después de "?").
     * @DateTimeFormat(iso = DATE) indica que la fecha viene como "2026-12-23".
     */
    @GetMapping("/horas-libres")
    public List<LocalTime> horasLibres(
            @RequestParam("barberoId") Long barberoId,
            @RequestParam("servicioId") Long servicioId,
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return turnoService.horasLibres(barberoId, servicioId, fecha);
    }

    /**
     * @RequestBody convierte el JSON del cuerpo de la petición en un TurnoRequest.
     * @Valid ejecuta las validaciones del DTO ANTES de entrar al método.
     * @ResponseStatus(CREATED) responde 201 (creado) en lugar de 200.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TurnoResponse reservar(@Valid @RequestBody TurnoRequest datos) {
        return turnoService.reservar(datos);
    }

    @GetMapping("/agenda")
    public AgendaResponse agenda(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return turnoService.agenda(fecha);
    }

    @GetMapping("/cliente")
    public List<TurnoResponse> turnosDeCliente(@RequestParam("telefono") String telefono) {
        return turnoService.turnosDeCliente(telefono);
    }

    /**
     * @PathVariable lee una parte de la RUTA: en /api/turnos/7/estado, id = 7.
     * Spring convierte el texto "COMPLETADO" en el enum EstadoTurno.COMPLETADO;
     * si el texto no existe en el enum, ManejadorErrores responde 400.
     */
    @PatchMapping("/{id}/estado")
    public TurnoResponse cambiarEstado(@PathVariable("id") Long id,
                                       @RequestParam("nuevo") EstadoTurno nuevo) {
        return turnoService.cambiarEstado(id, nuevo);
    }

    @PatchMapping("/{id}/cancelar")
    public TurnoResponse cancelarPorCliente(@PathVariable("id") Long id,
                                            @RequestParam("telefono") String telefono) {
        return turnoService.cancelarPorCliente(id, telefono);
    }
}
