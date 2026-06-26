package com.banco.cartera.exception;

import java.math.BigDecimal;

public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException(BigDecimal saldoActual, BigDecimal valorRequerido) {
        super("Saldo insuficiente. Saldo actual: " + saldoActual + ", valor requerido: " + valorRequerido);
    }
}