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

@Slf4j
@RestController
@RequestMapping("/api/billetera")
@RequiredArgsConstructor
@Tag(name = "Billetera", description = "Operaciones de la billetera virtual")
public class BilleteraController {

    private final BilleteraService billeteraService;

    @PostMapping("/recargar")
    @Operation(summary = "Recargar saldo", description = "Agrega saldo a la billetera del cliente")
    public ResponseEntity<ApiResponse<Void>> recargar(
            @Valid @RequestBody RecargaRequest request) {

        log.info("POST /api/billetera/recargar - documento: {}", request.documento());
        billeteraService.recargar(request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/pagar")
    @Operation(summary = "Iniciar pago", description = "Inicia una transacción y envía token de confirmación al email")
    public ResponseEntity<ApiResponse<PagoIniciadoResponse>> iniciarPago(
            @Valid @RequestBody PagoRequest request) {

        log.info("POST /api/billetera/pagar - documento: {}", request.documento());
        PagoIniciadoResponse response = billeteraService.iniciarPago(request);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/confirmar-pago")
    @Operation(summary = "Confirmar pago", description = "Confirma el pago usando el sessionId y token recibido por email")
    public ResponseEntity<ApiResponse<Void>> confirmarPago(
            @Valid @RequestBody ConfirmarPagoRequest request) {

        log.info("POST /api/billetera/confirmar-pago - sessionId: {}", request.sessionId());
        billeteraService.confirmarPago(request);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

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
