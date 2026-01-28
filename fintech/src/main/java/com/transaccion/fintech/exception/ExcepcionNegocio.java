package com.transaccion.fintech.exception;

// Excepción base para errores de negocio (validaciones, reglas, lógica)
// Todas las excepciones de negocio deben extender esta clase
public class ExcepcionNegocio extends RuntimeException {

    public ExcepcionNegocio(String mensaje) {
        super(mensaje);
    }
}