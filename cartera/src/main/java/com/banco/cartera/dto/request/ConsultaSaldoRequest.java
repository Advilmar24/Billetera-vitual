package com.banco.cartera.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ConsultaSaldoRequest(

        @NotBlank(message = "El documento es obligatorio") String documento,

        @NotBlank(message = "El celular es obligatorio") String celular) {
}