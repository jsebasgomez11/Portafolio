package com.transaccion.fintech.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.transaccion.fintech.dto.RespuestaTransaccion;
import com.transaccion.fintech.dto.SolicitudTransaccion;
import com.transaccion.fintech.exception.ExcepcionTransaccionInvalida;
import com.transaccion.fintech.model.EntidadTransaccion;
import com.transaccion.fintech.repository.RepositorioTransaccion;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PruebaServicioTransaccion {

        @Mock
        private RepositorioTransaccion repositorio;

        @InjectMocks
        private ServicioTransaccion servicio;

        @Test
        @DisplayName("Debe crear transacción con comisión alta cuando monto > 10000")
        void crearTransaccion_ComisionAlta() {
                BigDecimal monto = BigDecimal.valueOf(15000);
                SolicitudTransaccion solicitud = new SolicitudTransaccion(monto);
                BigDecimal comisionEsperada = BigDecimal.valueOf(15000).multiply(BigDecimal.valueOf(0.05));

                EntidadTransaccion entidadGuardada = EntidadTransaccion.builder()
                                .id(1L)
                                .monto(monto)
                                .comision(comisionEsperada)
                                .fechaCreacion(LocalDateTime.now())
                                .build();

                when(repositorio.save(any(EntidadTransaccion.class))).thenReturn(Mono.just(entidadGuardada));

                Mono<RespuestaTransaccion> resultado = servicio.crearTransaccion(solicitud);

                StepVerifier.create(resultado)
                                .expectNextMatches(
                                                respuesta -> respuesta.getComision().compareTo(comisionEsperada) == 0 &&
                                                                respuesta.getMonto().compareTo(monto) == 0 &&
                                                                respuesta.getId() == 1L)
                                .verifyComplete();
        }

        @Test
        @DisplayName("Debe crear transacción con comisión baja cuando monto <= 10000")
        void crearTransaccion_ComisionBaja() {
                BigDecimal monto = BigDecimal.valueOf(5000);
                SolicitudTransaccion solicitud = new SolicitudTransaccion(monto);
                BigDecimal comisionEsperada = BigDecimal.valueOf(5000).multiply(BigDecimal.valueOf(0.02));

                EntidadTransaccion entidadGuardada = EntidadTransaccion.builder()
                                .id(1L)
                                .monto(monto)
                                .comision(comisionEsperada)
                                .fechaCreacion(LocalDateTime.now())
                                .build();

                when(repositorio.save(any(EntidadTransaccion.class))).thenReturn(Mono.just(entidadGuardada));

                Mono<RespuestaTransaccion> resultado = servicio.crearTransaccion(solicitud);

                StepVerifier.create(resultado)
                                .expectNextMatches(
                                                respuesta -> respuesta.getComision().compareTo(comisionEsperada) == 0 &&
                                                                respuesta.getMonto().compareTo(monto) == 0)
                                .verifyComplete();
        }

        @Test
        @DisplayName("No debe aplicar comisión alta cuando monto es exactamente 10000")
        void crearTransaccion_CondicionLimite() {
                BigDecimal monto = BigDecimal.valueOf(10000);
                SolicitudTransaccion solicitud = new SolicitudTransaccion(monto);
                BigDecimal comisionEsperada = BigDecimal.valueOf(10000).multiply(BigDecimal.valueOf(0.02));

                EntidadTransaccion entidadGuardada = EntidadTransaccion.builder()
                                .id(1L)
                                .monto(monto)
                                .comision(comisionEsperada)
                                .fechaCreacion(LocalDateTime.now())
                                .build();

                when(repositorio.save(any(EntidadTransaccion.class))).thenReturn(Mono.just(entidadGuardada));

                Mono<RespuestaTransaccion> resultado = servicio.crearTransaccion(solicitud);

                StepVerifier.create(resultado)
                                .expectNextMatches(
                                                respuesta -> respuesta.getComision().compareTo(comisionEsperada) == 0)
                                .verifyComplete();
        }

        @Test
        @DisplayName("Debe lanzar ExcepcionTransaccionInvalida cuando monto es nulo")
        void crearTransaccion_MontoNulo_LanzaExcepcion() {
                SolicitudTransaccion solicitud = new SolicitudTransaccion(null);

                Mono<RespuestaTransaccion> resultado = servicio.crearTransaccion(solicitud);

                StepVerifier.create(resultado)
                                .expectErrorMatches(excepcion -> excepcion instanceof ExcepcionTransaccionInvalida &&
                                                excepcion.getMessage().equals("El monto no puede ser nulo"))
                                .verify();
        }

        @Test
        @DisplayName("Debe retornar todas las transacciones")
        void obtenerTodasTransacciones() {
                EntidadTransaccion entidad1 = EntidadTransaccion.builder()
                                .id(1L)
                                .monto(BigDecimal.valueOf(100))
                                .comision(BigDecimal.valueOf(2))
                                .fechaCreacion(LocalDateTime.now())
                                .build();

                EntidadTransaccion entidad2 = EntidadTransaccion.builder()
                                .id(2L)
                                .monto(BigDecimal.valueOf(200))
                                .comision(BigDecimal.valueOf(4))
                                .fechaCreacion(LocalDateTime.now())
                                .build();

                when(repositorio.findAll()).thenReturn(Flux.just(entidad1, entidad2));

                Flux<RespuestaTransaccion> resultado = servicio.obtenerTodasTransacciones();

                StepVerifier.create(resultado)
                                .expectNextCount(2)
                                .verifyComplete();
        }
}