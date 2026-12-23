package com.barberia.controller;

import com.barberia.dto.BarberoRequest;
import com.barberia.model.Barbero;
import com.barberia.service.BarberoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de barberos (la explicación de la capa CONTROLLER está en TurnoController).
 *
 *   GET   /api/barberos                      -> solo activos (página de reservas)
 *   GET   /api/barberos?todos=true           -> todos (página de gestión)
 *   POST  /api/barberos                      -> crear
 *   PUT   /api/barberos/{id}                 -> editar
 *   PATCH /api/barberos/{id}/activo?valor=   -> activar / desactivar
 *
 * Aquí devolvemos la entidad Barbero directamente porque no tiene relaciones
 * ni datos privados: el JSON sale limpio.
 */
@RestController
@RequestMapping("/api/barberos")
public class BarberoController {

    private final BarberoService barberoService;

    public BarberoController(BarberoService barberoService) {
        this.barberoService = barberoService;
    }

    // defaultValue = "false": si no envían ?todos, vale false
    @GetMapping
    public List<Barbero> listar(@RequestParam(name = "todos", defaultValue = "false") boolean todos) {
        return barberoService.listar(todos);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Barbero crear(@Valid @RequestBody BarberoRequest datos) {
        return barberoService.crear(datos);
    }

    @PutMapping("/{id}")
    public Barbero actualizar(@PathVariable("id") Long id, @Valid @RequestBody BarberoRequest datos) {
        return barberoService.actualizar(id, datos);
    }

    @PatchMapping("/{id}/activo")
    public Barbero cambiarActivo(@PathVariable("id") Long id, @RequestParam("valor") boolean valor) {
        return barberoService.cambiarActivo(id, valor);
    }
}
