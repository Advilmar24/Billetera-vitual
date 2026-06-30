package com.banco.cartera.exception;

public class TransaccionNotFoundException extends RuntimeException {

    public TransaccionNotFoundException(String sessionId) {
        super("No se encontró una transacción pendiente con sessionId: " + sessionId);
    }
}