package com.transaccion.fintech.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// DTO para recibir solicitudes de creación de transacciones
// Usado como parámetro en los endpoints POST
public class SolicitudTransaccion {

    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser mayor a cero")
    @JsonProperty("amount") // En JSON se llama "amount", internamente "monto"
    private BigDecimal monto;

    // Constructor vacío necesario para deserialización JSON
    public SolicitudTransaccion() {
    }

    // Constructor para pruebas y creación manual
    public SolicitudTransaccion(BigDecimal monto) {
        this.monto = monto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}