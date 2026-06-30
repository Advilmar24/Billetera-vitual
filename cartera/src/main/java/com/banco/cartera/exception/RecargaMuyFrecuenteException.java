package com.banco.cartera.exception;

public class RecargaMuyFrecuenteException extends RuntimeException {

    public RecargaMuyFrecuenteException(long segundosRestantes) {
        super("Debe esperar " + segundosRestantes + " segundos antes de recargar nuevamente");
    }
}