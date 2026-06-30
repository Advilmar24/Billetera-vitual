package com.banco.cartera.service;

import com.banco.cartera.dto.request.RegistrarClienteRequest;
import com.banco.cartera.dto.response.ClienteResponse;
import com.banco.cartera.entity.Billetera;
import com.banco.cartera.entity.Cliente;
import com.banco.cartera.exception.ClienteNotFoundException;
import com.banco.cartera.exception.ClienteYaExisteException;
import com.banco.cartera.repository.BilleteraRepository;
import com.banco.cartera.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Servicio encargado de la lógica de negocio para la gestión de clientes.
 * Provee métodos para registrar nuevos usuarios y buscar clientes existentes en base a sus credenciales básicas.
 * 
 * <p>El registro de un cliente desencadena automáticamente la creación de su respectiva billetera virtual.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final BilleteraRepository billeteraRepository;

    /**
     * Registra un nuevo cliente en la base de datos tras verificar la unicidad del documento.
     * Adicionalmente, inicializa su billetera virtual con un saldo de cero.
     *
     * @param request Datos del cliente a registrar (documento, nombres, email, celular).
     * @return {@link ClienteResponse} con la información del cliente registrado, incluyendo su ID generado.
     * @throws ClienteYaExisteException si el documento ya se encuentra registrado en el sistema.
     */
    @Transactional
    public ClienteResponse registrar(RegistrarClienteRequest request) {
        log.info("Registrando cliente con documento: {}", request.documento());

        if (clienteRepository.existsByDocumento(request.documento())) {
            throw new ClienteYaExisteException(request.documento());
        }

        Cliente cliente = Cliente.builder()
                .documento(request.documento())
                .nombres(request.nombres())
                .email(request.email())
                .celular(request.celular())
                .build();

        cliente = clienteRepository.save(cliente);
        log.info("Cliente creado con id: {}", cliente.getId());

        Billetera billetera = Billetera.builder()
                .cliente(cliente)
                .saldo(BigDecimal.ZERO)
                .build();

        billeteraRepository.save(billetera);
        log.info("Billetera creada para cliente id: {}", cliente.getId());

        return toResponse(cliente);
    }

    /**
     * Busca un cliente en base a su número de documento e identificación celular.
     * Este método es utilizado para verificar la identidad del cliente antes de realizar transacciones críticas.
     *
     * @param documento Número de documento de identidad del cliente.
     * @param celular   Número celular del cliente.
     * @return El objeto {@link Cliente} encontrado.
     * @throws ClienteNotFoundException si no existe ningún cliente que coincida con ambos datos provistos.
     */
    public Cliente buscarPorDocumentoYCelular(String documento, String celular) {
        return clienteRepository
                .findByDocumentoAndCelular(documento, celular)
                .orElseThrow(() -> new ClienteNotFoundException(documento, celular));
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getDocumento(),
                cliente.getNombres(),
                cliente.getEmail(),
                cliente.getCelular());
    }
}