package com.banco.cartera.exception;

import com.banco.cartera.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Controlador de asesoramiento global (Global Controller Advice) para la gestión centralizada de excepciones.
 * Captura las excepciones de validación de Spring y las excepciones de dominio personalizadas del negocio,
 * formateándolas de manera uniforme mediante el objeto estandarizado {@link ApiResponse}.
 * 
 * <p>Mapeos de códigos de error de negocio:</p>
 * <ul>
 *   <li><b>01:</b> Errores de validación de esquemas (HTTP 400 - BAD_REQUEST)</li>
 *   <li><b>02:</b> Entidad no encontrada o duplicada (HTTP 404 - NOT_FOUND, HTTP 409 - CONFLICT)</li>
 *   <li><b>03:</b> Saldo insuficiente para procesar la transacción (HTTP 422 - UNPROCESSABLE_ENTITY)</li>
 *   <li><b>04:</b> Problemas con transacciones (OTP inválido, expirada, no encontrada) (HTTP 422, 410, 404)</li>
 *   <li><b>05:</b> Límite de recarga excedido (Rate limiting - HTTP 429 - TOO_MANY_REQUESTS)</li>
 *   <li><b>99:</b> Error interno no controlado (HTTP 500 - INTERNAL_SERVER_ERROR)</li>
 * </ul>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidacion(
            MethodArgumentNotValidException ex) {

        String mensajes = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.warn("Error de validación: {}", mensajes);

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error("01", mensajes));
    }

    @ExceptionHandler(ClienteNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleClienteNotFound(
            ClienteNotFoundException ex) {

        log.warn("Cliente no encontrado: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("02", ex.getMessage()));
    }

    @ExceptionHandler(ClienteYaExisteException.class)
    public ResponseEntity<ApiResponse<Void>> handleClienteYaExiste(
            ClienteYaExisteException ex) {

        log.warn("Cliente duplicado: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error("02", ex.getMessage()));
    }

    @ExceptionHandler(SaldoInsuficienteException.class)
    public ResponseEntity<ApiResponse<Void>> handleSaldoInsuficiente(
            SaldoInsuficienteException ex) {

        log.warn("Saldo insuficiente: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.error("03", ex.getMessage()));
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ApiResponse<Void>> handleTokenInvalido(
            TokenInvalidoException ex) {

        log.warn("Token inválido: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.error("04", ex.getMessage()));
    }

    @ExceptionHandler(TransaccionExpiradaException.class)
    public ResponseEntity<ApiResponse<Void>> handleTransaccionExpirada(
            TransaccionExpiradaException ex) {

        log.warn("Transacción expirada: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.GONE)
                .body(ApiResponse.error("04", ex.getMessage()));
    }

    @ExceptionHandler(TransaccionNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleTransaccionNotFound(
            TransaccionNotFoundException ex) {

        log.warn("Transacción no encontrada: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("04", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {

        log.error("Error interno no controlado: {}", ex.getMessage(), ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("99", "Error interno del servidor"));
    }

    @ExceptionHandler(RecargaMuyFrecuenteException.class)
    public ResponseEntity<ApiResponse<Void>> handleRecargaMuyFrecuente(RecargaMuyFrecuenteException ex) {

        log.warn("Recarga rechazada por rate limiting: {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ApiResponse.error("05", ex.getMessage()));
    }
}