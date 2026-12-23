package com.barberia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

/**
 * DTO de ENTRADA para crear o editar un barbero (página de gestión).
 * Que la hora de fin sea DESPUÉS de la de inicio no se puede expresar con una anotación
 * simple: esa regla se revisa en BarberoService.
 */
public record BarberoRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String nombre,

        @Size(max = 80, message = "La especialidad admite hasta 80 caracteres")
        String especialidad,

        @NotNull(message = "La hora de entrada es obligatoria")
        LocalTime horaInicio,

        @NotNull(message = "La hora de salida es obligatoria")
        LocalTime horaFin
) {
}
