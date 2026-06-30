package com.banco.cartera.exception;

public class TokenInvalidoException extends RuntimeException {

    public TokenInvalidoException() {
        super("El token ingresado es inválido o no corresponde a la sesión");
    }
}
