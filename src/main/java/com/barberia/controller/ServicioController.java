package com.barberia.controller;

import com.barberia.dto.ServicioRequest;
import com.barberia.model.Servicio;
import com.barberia.service.ServicioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de servicios.
 *
 *   GET   /api/servicios                      -> solo activos
 *   GET   /api/servicios?todos=true           -> todos
 *   POST  /api/servicios                      -> crear
 *   PUT   /api/servicios/{id}                 -> editar
 *   PATCH /api/servicios/{id}/activo?valor=   -> activar / desactivar
 */
@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    @GetMapping
    public List<Servicio> listar(@RequestParam(name = "todos", defaultValue = "false") boolean todos) {
        return servicioService.listar(todos);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Servicio crear(@Valid @RequestBody ServicioRequest datos) {
        return servicioService.crear(datos);
    }

    @PutMapping("/{id}")
    public Servicio actualizar(@PathVariable("id") Long id, @Valid @RequestBody ServicioRequest datos) {
        return servicioService.actualizar(id, datos);
    }

    @PatchMapping("/{id}/activo")
    public Servicio cambiarActivo(@PathVariable("id") Long id, @RequestParam("valor") boolean valor) {
        return servicioService.cambiarActivo(id, valor);
    }
}
