package com.barberia.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ============================================================
 *  CAPA DTO (Data Transfer Object = objeto para transportar datos)
 * ============================================================
 * ¿Qué es?  Clases sencillas que solo llevan datos entre el navegador y el servidor.
 *   - Los "Request" son lo que ENTRA (el JSON que envía el navegador).
 *   - Los "Response" son lo que SALE (el JSON que devolvemos).
 * ¿Para qué sirve?  Para NO exponer las entidades directamente:
 *   1. Seguridad: el navegador no puede enviar campos que no debe (precio, estado...).
 *   2. Validación: aquí se ponen las reglas de formato (@NotBlank, @Pattern...).
 *   3. Control: decidimos exactamente qué datos se muestran.
 *
 * Se escriben como "record" (Java 16+): una clase de solo lectura donde Java crea
 * solo el constructor, los getters (nombreCliente(), sin "get") y equals/toString.
 *
 * Este DTO es lo que envía el navegador al RESERVAR un turno.
 * Las validaciones se ejecutan cuando el controller tiene @Valid; si alguna falla,
 * Spring lanza MethodArgumentNotValidException y ManejadorErrores responde 400.
 */
public record TurnoRequest(

        // @NotNull: no puede faltar (para números, fechas, objetos)
        @NotNull(message = "Elige un servicio")
        Long servicioId,

        @NotNull(message = "Elige un barbero")
        Long barberoId,

        // @FutureOrPresent: hoy o una fecha futura (no se reserva en el pasado)
        @NotNull(message = "Elige una fecha")
        @FutureOrPresent(message = "La fecha no puede ser pasada")
        LocalDate fecha,

        @NotNull(message = "Elige una hora")
        LocalTime horaInicio,

        // @NotBlank: para textos, no puede ser null, "" ni solo espacios
        @NotBlank(message = "Escribe tu nombre")
        @Size(max = 80, message = "El nombre admite hasta 80 caracteres")
        String nombreCliente,

        // @Pattern: el texto debe cumplir una expresión regular. \\d{10} = exactamente 10 números
        @NotBlank(message = "Escribe tu teléfono")
        @Pattern(regexp = "\\d{10}", message = "El teléfono debe tener 10 números")
        String telefono,

        @Size(max = 150, message = "La nota admite hasta 150 caracteres")
        String nota
) {
}
