package com.banco.cartera.controller;

import com.banco.cartera.dto.request.ConfirmarPagoRequest;
import com.banco.cartera.dto.request.ConsultaSaldoRequest;
import com.banco.cartera.dto.request.PagoRequest;
import com.banco.cartera.dto.request.RecargaRequest;
import com.banco.cartera.dto.response.ApiResponse;
import com.banco.cartera.dto.response.PagoIniciadoResponse;
import com.banco.cartera.dto.response.SaldoResponse;
import com.banco.cartera.service.BilleteraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST que gestiona las operaciones transaccionales y de consulta sobre las billeteras de los clientes.
 * Proporciona endpoints para recargar saldo, iniciar y confirmar pagos mediante flujos OTP de 2 fases,
 * y consultar el saldo disponible.
 */
@Slf4j
@RestController
@RequestMapping("/api/billetera")
@RequiredArgsConstructor
@Tag(name = "Billetera", description = "Operaciones de la billetera virtual")
public class BilleteraController {

    private final BilleteraService billeteraService;

    /**
     * Recarga el saldo de la billetera virtual de un cliente específico.
     * <p>Aplica una restricción de tiempo donde no se permiten recargas consecutivas
     * en un lapso menor a 5 minutos para prevenir fraude y duplicación involuntaria.</p>
     *
     * @param request Datos para la recarga, incluyendo el documento del cliente, número celular y el monto.
     * @return {@link ResponseEntity} con {@link ApiResponse} vacío indicando éxito (HTTP 200).
     */
    @PostMapping("/recargar")
    @Operation(summary = "Recargar saldo", description = "Agrega saldo a la billetera del cliente")
    public ResponseEntity<ApiResponse<Void>> recargar(
            @Valid @RequestBody RecargaRequest request) {

        log.info("POST /api/billetera/recargar - documento: {}", request.documento());
        billeteraService.recargar(request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    /**
     * Inicia una transacción de pago en dos fases. 
     * <p>Verifica si el cliente cuenta con saldo suficiente, genera un identificador de sesión único (sessionId),
     * un código OTP de confirmación de 6 dígitos, y envía este código al correo electrónico registrado del cliente.</p>
     *
     * @param request Datos de la solicitud de pago, incluyendo documento del cliente, celular y el monto a pagar.
     * @return {@link ResponseEntity} con {@link PagoIniciadoResponse} que contiene el sessionId e instrucciones de confirmación.
     */
    @PostMapping("/pagar")
    @Operation(summary = "Iniciar pago", description = "Inicia una transacción y envía token de confirmación al email")
    public ResponseEntity<ApiResponse<PagoIniciadoResponse>> iniciarPago(
            @Valid @RequestBody PagoRequest request) {

        log.info("POST /api/billetera/pagar - documento: {}", request.documento());
        PagoIniciadoResponse response = billeteraService.iniciarPago(request);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    /**
     * Confirma y consolida un pago previamente iniciado (Fase 2 del flujo de pagos).
     * <p>Valida que el token OTP ingresado coincida con el generado para la sesión y que la transacción no haya expirado (límite de 15 minutos).
     * Si todo es correcto, debita el saldo de la billetera virtual del cliente y marca la transacción como completada.</p>
     *
     * @param request Datos de confirmación que incluyen el sessionId y el código de verificación (token) de 6 dígitos.
     * @return {@link ResponseEntity} con {@link ApiResponse} vacío indicando confirmación exitosa (HTTP 200).
     */
    @PostMapping("/confirmar-pago")
    @Operation(summary = "Confirmar pago", description = "Confirma el pago usando el sessionId y token recibido por email")
    public ResponseEntity<ApiResponse<Void>> confirmarPago(
            @Valid @RequestBody ConfirmarPagoRequest request) {

        log.info("POST /api/billetera/confirmar-pago - sessionId: {}", request.sessionId());
        billeteraService.confirmarPago(request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    /**
     * Obtiene el saldo actual y el nombre del cliente de su billetera virtual asociada.
     *
     * @param documento Número de identificación del cliente.
     * @param celular   Número telefónico celular registrado.
     * @return {@link ResponseEntity} con {@link SaldoResponse} que contiene el saldo actual y nombre del cliente.
     */
    @GetMapping("/saldo")
    @Operation(summary = "Consultar saldo", description = "Retorna el saldo actual de la billetera del cliente")
    public ResponseEntity<ApiResponse<SaldoResponse>> consultarSaldo(
            @RequestParam String documento,
            @RequestParam String celular) {

        log.info("GET /api/billetera/saldo - documento: {}", documento);
        ConsultaSaldoRequest request = new ConsultaSaldoRequest(documento, celular);
        SaldoResponse response = billeteraService.consultarSaldo(request);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }
}
