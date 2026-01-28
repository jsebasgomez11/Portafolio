package com.transaccion.fintech.exception.handler;

import com.transaccion.fintech.exception.ExcepcionNegocio;
import com.transaccion.fintech.exception.ExcepcionTransaccionInvalida;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// Manejador global de excepciones para toda la aplicación
// Captura y procesa todas las excepciones no manejadas en los controladores
@ControllerAdvice
public class ManejadorErrorGlobal {

    // Maneja errores de validación (@Valid fallido)
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, Object>>> manejarExcepcionValidacion(
            WebExchangeBindException ex) {

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("status", HttpStatus.BAD_REQUEST.value());
        respuesta.put("error", "Error de Validación");

        // Extrae errores de campo específicos
        Map<String, String> errores = new HashMap<>();
        ex.getFieldErrors().forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));

        respuesta.put("message", errores);

        return Mono.just(ResponseEntity.badRequest().body(respuesta));
    }

    // Maneja transacciones inválidas (400 Bad Request)
    @ExceptionHandler(ExcepcionTransaccionInvalida.class)
    public Mono<ResponseEntity<Map<String, Object>>> manejarExcepcionTransaccionInvalida(
            ExcepcionTransaccionInvalida ex) {

        return construirRespuestaError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    // Maneja excepciones generales de negocio (422 Unprocessable Entity)
    @ExceptionHandler(ExcepcionNegocio.class)
    public Mono<ResponseEntity<Map<String, Object>>> manejarExcepcionNegocio(
            ExcepcionNegocio ex) {

        return construirRespuestaError(ex.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY);
    }

    // Captura cualquier excepción no manejada (500 Internal Server Error)
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> manejarTodasExcepciones(Exception ex) {

        return construirRespuestaError("Error interno del servidor", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Método helper para construir respuestas de error consistentes
    private Mono<ResponseEntity<Map<String, Object>>> construirRespuestaError(
            String mensaje, HttpStatus estado) {

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("timestamp", LocalDateTime.now());
        respuesta.put("status", estado.value());
        respuesta.put("error", estado.getReasonPhrase());
        respuesta.put("message", mensaje);

        return Mono.just(new ResponseEntity<>(respuesta, estado));
    }
}