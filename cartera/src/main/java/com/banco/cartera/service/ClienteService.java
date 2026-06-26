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

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final BilleteraRepository billeteraRepository;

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