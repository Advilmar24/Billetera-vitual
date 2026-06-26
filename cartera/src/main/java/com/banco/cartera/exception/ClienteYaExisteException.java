package com.banco.cartera.exception;

public class ClienteYaExisteException extends RuntimeException {

    public ClienteYaExisteException(String documento) {
        super("Ya existe un cliente registrado con el documento: " + documento);
    }
}