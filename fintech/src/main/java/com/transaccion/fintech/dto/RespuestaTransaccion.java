package com.transaccion.fintech.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO para enviar respuestas de transacciones creadas/consultadas
// Usado como respuesta en los endpoints GET y POST
public class RespuestaTransaccion {

    private Long id; // ID único de la transacción

    @JsonProperty("amount") // En JSON se llama "amount"
    private BigDecimal monto; // Monto de la transacción

    @JsonProperty("commission") // En JSON se llama "commission"
    private BigDecimal comision; // Comisión calculada

    @JsonProperty("createdAt") // En JSON se llama "createdAt"
    private LocalDateTime fechaCreacion; // Fecha de creación

    // Constructor vacío para deserialización
    public RespuestaTransaccion() {
    }

    // Constructor principal para creación manual
    public RespuestaTransaccion(Long id, BigDecimal monto, BigDecimal comision, LocalDateTime fechaCreacion) {
        this.id = id;
        this.monto = monto;
        this.comision = comision;
        this.fechaCreacion = fechaCreacion;
    }

    // --- Getters y Setters ---

    public Long getId() {
        return id;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public BigDecimal getComision() {
        return comision;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public void setComision(BigDecimal comision) {
        this.comision = comision;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}