package com.banco.cartera.dto.response;

public record ClienteResponse(
        Long id,
        String documento,
        String nombres,
        String email,
        String celular) {
}