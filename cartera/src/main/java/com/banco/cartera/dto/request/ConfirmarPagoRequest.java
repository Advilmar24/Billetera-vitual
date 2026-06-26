package com.banco.cartera.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ConfirmarPagoRequest(

        @NotBlank(message = "El sessionId es obligatorio") String sessionId,

        @NotBlank(message = "El token es obligatorio") @Pattern(regexp = "\\d{6}", message = "El token debe ser numérico de 6 dígitos") String token) {
}