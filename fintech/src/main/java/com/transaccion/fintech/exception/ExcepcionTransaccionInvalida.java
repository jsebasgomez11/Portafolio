package com.transaccion.fintech.exception;

// Excepción para transacciones inválidas (monto nulo, reglas de negocio violadas)
// Extiende ExcepcionNegocio para manejo consistente de errores
public class ExcepcionTransaccionInvalida extends ExcepcionNegocio {

    public ExcepcionTransaccionInvalida(String mensaje) {
        super(mensaje);
    }
}