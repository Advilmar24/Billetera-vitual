package com.banco.cartera.exception;

public class TransaccionExpiradaException extends RuntimeException {

    public TransaccionExpiradaException() {
        super("La transacción ha expirado. Por favor inicie un nuevo pago");
    }
}
