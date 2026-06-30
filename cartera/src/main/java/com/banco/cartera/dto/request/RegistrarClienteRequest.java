package com.banco.cartera.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrarClienteRequest(

        @NotBlank(message = "El documento es obligatorio") @Size(max = 20, message = "El documento no puede superar 20 caracteres") String documento,

        @NotBlank(message = "Los nombres son obligatorios") @Size(max = 100, message = "Los nombres no pueden superar 100 caracteres") String nombres,

        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") String email,

        @NotBlank(message = "El celular es obligatorio") @Size(min = 7, max = 15, message = "El celular debe tener entre 7 y 15 caracteres") String celular) {
}
