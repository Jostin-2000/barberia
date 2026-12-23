package com.barberia.exception;

import com.barberia.dto.ErrorApi;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * MANEJADOR GLOBAL DE ERRORES.
 *
 * @RestControllerAdvice = "vigila a TODOS los controllers". Cuando un controller (o el
 * service que llama) lanza una excepción, Spring busca aquí un método @ExceptionHandler
 * para ese tipo de excepción y usa su respuesta.
 *
 * ¿Para qué sirve?  Sin esta clase, el navegador recibiría un error 500 con un texto
 * técnico enorme. Con ella, siempre recibe un JSON claro: { "estado": 400, "mensaje": "..." }
 * y los controllers quedan limpios, sin try/catch.
 */
@RestControllerAdvice
public class ManejadorErrores {

    /** Algo no existe -> 404 Not Found */
    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<ErrorApi> noEncontrado(NoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /** Se rompió una regla de la barbería -> 400 Bad Request */
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorApi> reglaNegocio(ReglaNegocioException ex) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Fallaron las validaciones de un DTO (@NotBlank, @Pattern...) -> 400.
     * Puede haber varios errores a la vez: se juntan todos los mensajes separados por ". "
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> validacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())   // el texto de message = "..."
                .distinct()                                 // sin repetidos
                .collect(Collectors.joining(". "));
        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    /**
     * Datos con formato imposible de leer -> 400:
     * JSON mal escrito, "abc" donde va un número, una fecha inválida o un parámetro que falta.
     */
    @ExceptionHandler({HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorApi> datosIlegibles(Exception ex) {
        return responder(HttpStatus.BAD_REQUEST, "Los datos enviados no tienen un formato válido");
    }

    /** PostgreSQL rechazó un dato repetido (por ejemplo, el mismo teléfono al mismo tiempo) -> 409 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> duplicado(DataIntegrityViolationException ex) {
        return responder(HttpStatus.CONFLICT, "Ese dato ya está registrado. Inténtalo de nuevo");
    }

    /**
     * Arma la respuesta. ResponseEntity permite elegir el código HTTP y el cuerpo (body).
     */
    private ResponseEntity<ErrorApi> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorApi(estado.value(), mensaje));
    }
}
