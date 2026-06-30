package com.banco.cartera.dto.response;

import java.math.BigDecimal;

public record SaldoResponse(
        BigDecimal saldo,
        String nombres) {
}