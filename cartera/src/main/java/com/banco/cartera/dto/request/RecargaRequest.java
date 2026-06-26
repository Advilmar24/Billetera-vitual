package com.banco.cartera.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record RecargaRequest(

        @NotBlank(message = "El documento es obligatorio") String documento,

        @NotBlank(message = "El celular es obligatorio") String celular,

        @NotNull(message = "El valor es obligatorio") @Positive(message = "El valor debe ser mayor a 0") BigDecimal valor) {
}
