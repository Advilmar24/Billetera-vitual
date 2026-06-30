package com.banco.cartera.controller;

import com.banco.cartera.dto.request.RegistrarClienteRequest;
import com.banco.cartera.dto.response.ApiResponse;
import com.banco.cartera.dto.response.ClienteResponse;
import com.banco.cartera.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST encargado de gestionar las operaciones relacionadas con los clientes.
 * Proporciona endpoints para el registro y gestión de usuarios dentro de la plataforma de cartera virtual.
 * 
 * <p>Esta clase utiliza Lombok para la inyección de dependencias por constructor y SLF4J para el registro de logs.</p>
 */
@Slf4j
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Gestión de clientes")
public class ClienteController {

    private final ClienteService clienteService;

    /**
     * Registra un nuevo cliente en el sistema y crea de forma automática una billetera virtual asociada con saldo inicial de cero.
     *
     * @param request Datos de registro del cliente (documento, nombres, email, celular) validados.
     * @return Respuesta con el objeto {@link ClienteResponse} envuelto en un {@link ApiResponse} y estado HTTP 201 (CREATED).
     */
    @PostMapping("/registrar")
    @Operation(summary = "Registrar nuevo cliente", description = "Registra un cliente y crea su billetera con saldo cero")
    public ResponseEntity<ApiResponse<ClienteResponse>> registrar(
            @Valid @RequestBody RegistrarClienteRequest request) {

        log.info("POST /api/clientes/registrar - documento: {}", request.documento());
        ClienteResponse response = clienteService.registrar(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok(response));
    }
}