package com.banco.cartera.exception;

public class ClienteNotFoundException extends RuntimeException {

    public ClienteNotFoundException(String documento) {
        super("Cliente no encontrado con documento: " + documento);
    }

    public ClienteNotFoundException(String documento, String celular) {
        super("Cliente no encontrado con documento: " + documento + " y celular: " + celular);
    }
}
