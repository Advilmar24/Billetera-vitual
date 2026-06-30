package com.banco.cartera.dto.response;

import lombok.Builder;

@Builder
public record ApiResponse<T>(
        boolean success,
        String codError,
        String messageError,
        T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .codError("00")
                .messageError("Operación exitosa")
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(String codError, String messageError) {
        return ApiResponse.<T>builder()
                .success(false)
                .codError(codError)
                .messageError(messageError)
                .data(null)
                .build();
    }
}
