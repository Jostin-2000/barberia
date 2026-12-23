package com.barberia.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO de ENTRADA para crear o editar un servicio (página de gestión).
 */
public record ServicioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre admite hasta 60 caracteres")
        String nombre,

        // @Min / @Max: límites para números enteros
        @NotNull(message = "La duración es obligatoria")
        @Min(value = 5, message = "La duración mínima es 5 minutos")
        @Max(value = 240, message = "La duración máxima es 240 minutos")
        Integer duracionMinutos,

        // @DecimalMin para BigDecimal; @Digits limita enteros y decimales (como NUMERIC(10,2))
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
        @Digits(integer = 8, fraction = 2, message = "El precio admite 2 decimales")
        BigDecimal precio,

        @Size(max = 200, message = "La descripción admite hasta 200 caracteres")
        String descripcion
) {
}
