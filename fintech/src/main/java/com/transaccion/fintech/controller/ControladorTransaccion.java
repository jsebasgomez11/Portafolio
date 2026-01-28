package com.transaccion.fintech.controller;

import com.transaccion.fintech.dto.SolicitudTransaccion;
import com.transaccion.fintech.dto.RespuestaTransaccion;
import com.transaccion.fintech.service.ServicioTransaccion;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

// Controlador REST para operaciones de transacciones
// Expone endpoints para crear y consultar transacciones
@RestController
@RequestMapping("/api/transactions") // Ruta base para todos los endpoints
@CrossOrigin(origins = "*") // Permite peticiones desde cualquier origen (ajustar en producción)
public class ControladorTransaccion {

    private final ServicioTransaccion servicio;

    // Inyección del servicio mediante constructor
    public ControladorTransaccion(ServicioTransaccion servicio) {
        this.servicio = servicio;
    }

    // Crea una nueva transacción
    // POST /api/transactions
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Retorna 201 Created en éxito
    public Mono<RespuestaTransaccion> crearTransaccion(
            @Valid @RequestBody SolicitudTransaccion solicitud) { // @Valid activa validaciones del DTO

        return servicio.crearTransaccion(solicitud);
    }

    // Obtiene todas las transacciones registradas
    // GET /api/transactions
    @GetMapping
    public Flux<RespuestaTransaccion> obtenerTodasTransacciones() {
        return servicio.obtenerTodasTransacciones();
    }
}