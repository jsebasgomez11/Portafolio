package com.transaccion.fintech.exception.handler;

import com.transaccion.fintech.exception.ExcepcionNegocio;
import com.transaccion.fintech.exception.ExcepcionTransaccionInvalida;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

class PruebaManejadorErrorGlobal {

        private final ManejadorErrorGlobal manejador = new ManejadorErrorGlobal();

        @Test
        @DisplayName("Debe manejar ExcepcionTransaccionInvalida retornando BAD_REQUEST")
        void manejarExcepcionTransaccionInvalida() {
                ExcepcionTransaccionInvalida excepcion = new ExcepcionTransaccionInvalida("Transacción inválida");

                Mono<ResponseEntity<Map<String, Object>>> resultado = manejador
                                .manejarExcepcionTransaccionInvalida(excepcion);

                StepVerifier.create(resultado)
                                .expectNextMatches(respuesta -> respuesta.getStatusCode() == HttpStatus.BAD_REQUEST &&
                                                "Transacción inválida".equals(respuesta.getBody().get("message")))
                                .verifyComplete();
        }

        @Test
        @DisplayName("Debe manejar ExcepcionNegocio retornando UNPROCESSABLE_ENTITY")
        void manejarExcepcionNegocio() {
                ExcepcionNegocio excepcion = new ExcepcionNegocio("Error de negocio");

                Mono<ResponseEntity<Map<String, Object>>> resultado = manejador.manejarExcepcionNegocio(excepcion);

                StepVerifier.create(resultado)
                                .expectNextMatches(respuesta -> respuesta
                                                .getStatusCode() == HttpStatus.UNPROCESSABLE_ENTITY &&
                                                "Error de negocio".equals(respuesta.getBody().get("message")))
                                .verifyComplete();
        }

        @Test
        @DisplayName("Debe manejar excepción genérica retornando INTERNAL_SERVER_ERROR")
        void manejarTodasExcepciones() {
                Exception excepcion = new RuntimeException("Error inesperado");

                Mono<ResponseEntity<Map<String, Object>>> resultado = manejador.manejarTodasExcepciones(excepcion);

                StepVerifier.create(resultado)
                                .expectNextMatches(respuesta -> respuesta
                                                .getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR &&
                                                "Error interno del servidor".equals(respuesta.getBody().get("message")))
                                .verifyComplete();
        }
}