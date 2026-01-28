package com.transaccion.fintech.service;

import com.transaccion.fintech.dto.SolicitudTransaccion;
import com.transaccion.fintech.dto.RespuestaTransaccion;
import com.transaccion.fintech.exception.ExcepcionTransaccionInvalida;
import com.transaccion.fintech.model.EntidadTransaccion;
import com.transaccion.fintech.repository.RepositorioTransaccion;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ServicioTransaccion {

    private final RepositorioTransaccion repositorio;

    public ServicioTransaccion(RepositorioTransaccion repositorio) {
        this.repositorio = repositorio;
    }

    public Mono<RespuestaTransaccion> crearTransaccion(SolicitudTransaccion solicitud) {
        if (solicitud.getMonto() == null) {
            return Mono.error(new ExcepcionTransaccionInvalida("El monto no puede ser nulo"));
        }

        BigDecimal monto = solicitud.getMonto();
        BigDecimal comision;

        if (monto.compareTo(BigDecimal.valueOf(10000)) > 0) {
            comision = monto.multiply(BigDecimal.valueOf(0.05));
        } else {
            comision = monto.multiply(BigDecimal.valueOf(0.02));
        }

        EntidadTransaccion entidad = EntidadTransaccion.builder()
                .monto(monto)
                .comision(comision)
                .fechaCreacion(LocalDateTime.now())
                .build();

        return repositorio.save(entidad)
                .map(this::mapToRespuesta);
    }

    public Flux<RespuestaTransaccion> obtenerTodasTransacciones() {
        return repositorio.findAll()
                .map(this::mapToRespuesta);
    }

    private RespuestaTransaccion mapToRespuesta(EntidadTransaccion entidad) {
        return new RespuestaTransaccion(
                entidad.getId(),
                entidad.getMonto(),
                entidad.getComision(),
                entidad.getFechaCreacion());
    }
}
