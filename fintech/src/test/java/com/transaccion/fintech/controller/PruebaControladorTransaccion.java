package com.transaccion.fintech.controller;

import com.transaccion.fintech.dto.SolicitudTransaccion;
import com.transaccion.fintech.dto.RespuestaTransaccion;
import com.transaccion.fintech.exception.ExcepcionTransaccionInvalida;
import com.transaccion.fintech.service.ServicioTransaccion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@WebFluxTest(ControladorTransaccion.class)
class PruebaControladorTransaccion {

        @Autowired
        private WebTestClient clienteWebPrueba;

        @MockBean
        private ServicioTransaccion servicio;

        @Test
        @DisplayName("Debe crear transacción exitosamente")
        void crearTransaccion_Exito() {
                SolicitudTransaccion solicitud = new SolicitudTransaccion(BigDecimal.valueOf(100));
                RespuestaTransaccion respuesta = new RespuestaTransaccion(1L, BigDecimal.valueOf(100),
                                BigDecimal.valueOf(2), LocalDateTime.now());

                when(servicio.crearTransaccion(any(SolicitudTransaccion.class))).thenReturn(Mono.just(respuesta));

                clienteWebPrueba.post()
                                .uri("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(solicitud)
                                .exchange()
                                .expectStatus().isCreated()
                                .expectBody(RespuestaTransaccion.class)
                                .value(res -> {
                                        assert res.getId().equals(1L);
                                        assert res.getMonto().intValue() == 100;
                                });
        }

        @Test
        @DisplayName("Debe fallar cuando la validación falla (monto negativo)")
        void crearTransaccion_ValidacionFallida() {
                SolicitudTransaccion solicitud = new SolicitudTransaccion(BigDecimal.valueOf(-10));

                clienteWebPrueba.post()
                                .uri("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(solicitud)
                                .exchange()
                                .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("Debe retornar 400 cuando el servicio lanza ExcepcionTransaccionInvalida")
        void crearTransaccion_ServicioLanzaExcepcion() {
                SolicitudTransaccion solicitud = new SolicitudTransaccion(BigDecimal.valueOf(100));

                when(servicio.crearTransaccion(any(SolicitudTransaccion.class)))
                                .thenReturn(Mono.error(new ExcepcionTransaccionInvalida("Error personalizado")));

                clienteWebPrueba.post()
                                .uri("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(solicitud)
                                .exchange()
                                .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("Debe retornar todas las transacciones")
        void obtenerTodasTransacciones_Exito() {
                RespuestaTransaccion respuesta1 = new RespuestaTransaccion(1L, BigDecimal.valueOf(100),
                                BigDecimal.valueOf(2), LocalDateTime.now());
                RespuestaTransaccion respuesta2 = new RespuestaTransaccion(2L, BigDecimal.valueOf(200),
                                BigDecimal.valueOf(4), LocalDateTime.now());

                when(servicio.obtenerTodasTransacciones()).thenReturn(Flux.just(respuesta1, respuesta2));

                clienteWebPrueba.get()
                                .uri("/api/transactions")
                                .exchange()
                                .expectStatus().isOk()
                                .expectBodyList(RespuestaTransaccion.class)
                                .hasSize(2);
        }
}