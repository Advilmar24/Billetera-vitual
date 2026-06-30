package com.banco.cartera.service;

import com.banco.cartera.dto.request.ConfirmarPagoRequest;
import com.banco.cartera.dto.request.ConsultaSaldoRequest;
import com.banco.cartera.dto.request.PagoRequest;
import com.banco.cartera.dto.request.RecargaRequest;
import com.banco.cartera.dto.response.PagoIniciadoResponse;
import com.banco.cartera.dto.response.SaldoResponse;
import com.banco.cartera.entity.Billetera;
import com.banco.cartera.entity.Cliente;
import com.banco.cartera.entity.EstadoTransaccion;
import com.banco.cartera.entity.TransaccionPendiente;
import com.banco.cartera.exception.RecargaMuyFrecuenteException;
import com.banco.cartera.exception.SaldoInsuficienteException;
import com.banco.cartera.exception.TokenInvalidoException;
import com.banco.cartera.exception.TransaccionExpiradaException;
import com.banco.cartera.exception.TransaccionNotFoundException;
import com.banco.cartera.repository.BilleteraRepository;
import com.banco.cartera.repository.TransaccionPendienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BilleteraService {

    private final BilleteraRepository billeteraRepository;
    private final TransaccionPendienteRepository transaccionRepository;
    private final ClienteService clienteService;
    private final EmailService emailService;

    @Transactional
    public void recargar(RecargaRequest request) {
        log.info("Recargando billetera para documento: {}", request.documento());

        Cliente cliente = clienteService
                .buscarPorDocumentoYCelular(request.documento(), request.celular());

        Billetera billetera = billeteraRepository
                .findByClienteWithLock(cliente)
                .orElseThrow();

        if (billetera.getUltimaRecarga() != null) {
            LocalDateTime proximaRecargaPermitida = billetera.getUltimaRecarga().plusMinutes(5);

            if (LocalDateTime.now().isBefore(proximaRecargaPermitida)) {
                long segundosRestantes = Duration.between(LocalDateTime.now(), proximaRecargaPermitida).getSeconds();

                throw new RecargaMuyFrecuenteException(segundosRestantes);
            }
        }
        billetera.setSaldo(billetera.getSaldo().add(request.valor()));
        billetera.setUltimaRecarga(LocalDateTime.now());
        billeteraRepository.save(billetera);

        log.info("Recarga exitosa. Nuevo saldo: {}", billetera.getSaldo());
    }

    @Transactional
    public PagoIniciadoResponse iniciarPago(PagoRequest request) {
        log.info("Iniciando pago para documento: {}", request.documento());

        Cliente cliente = clienteService
                .buscarPorDocumentoYCelular(request.documento(), request.celular());

        Billetera billetera = billeteraRepository
                .findByClienteWithLock(cliente)
                .orElseThrow();

        if (billetera.getSaldo().compareTo(request.valor()) < 0) {
            throw new SaldoInsuficienteException(billetera.getSaldo(), request.valor());
        }

        String token = String.format("%06d", new Random().nextInt(999999));
        String sessionId = UUID.randomUUID().toString();

        TransaccionPendiente transaccion = TransaccionPendiente.builder()
                .sessionId(sessionId)
                .token(token)
                .valor(request.valor())
                .cliente(cliente)
                .expiracion(LocalDateTime.now().plusMinutes(15))
                .estado(EstadoTransaccion.PENDIENTE)
                .build();

        transaccionRepository.save(transaccion);
        log.info("Transacción creada con sessionId: {}", sessionId);

        emailService.enviarToken(cliente.getEmail(), cliente.getNombres(), token);

        return new PagoIniciadoResponse(
                sessionId,
                "Se ha enviado un código de confirmación a su email");
    }

    @Transactional
    public void confirmarPago(ConfirmarPagoRequest request) {
        log.info("Confirmando pago con sessionId: {}", request.sessionId());

        TransaccionPendiente transaccion = transaccionRepository
                .findBySessionIdAndEstado(request.sessionId(), EstadoTransaccion.PENDIENTE)
                .orElseThrow(() -> new TransaccionNotFoundException(request.sessionId()));

        if (LocalDateTime.now().isAfter(transaccion.getExpiracion())) {
            transaccion.setEstado(EstadoTransaccion.EXPIRADA);
            transaccionRepository.save(transaccion);
            throw new TransaccionExpiradaException();
        }

        if (!transaccion.getToken().equals(request.token())) {
            throw new TokenInvalidoException();
        }

        Billetera billetera = billeteraRepository
                .findByClienteWithLock(transaccion.getCliente())
                .orElseThrow();

        if (billetera.getSaldo().compareTo(transaccion.getValor()) < 0) {
            throw new SaldoInsuficienteException(billetera.getSaldo(), transaccion.getValor());
        }

        billetera.setSaldo(billetera.getSaldo().subtract(transaccion.getValor()));
        billeteraRepository.save(billetera);

        transaccion.setEstado(EstadoTransaccion.COMPLETADA);
        transaccionRepository.save(transaccion);

        log.info("Pago confirmado. Nuevo saldo: {}", billetera.getSaldo());
    }

    @Transactional(readOnly = true)
    public SaldoResponse consultarSaldo(ConsultaSaldoRequest request) {
        log.info("Consultando saldo para documento: {}", request.documento());

        Cliente cliente = clienteService
                .buscarPorDocumentoYCelular(request.documento(), request.celular());

        Billetera billetera = billeteraRepository
                .findByCliente(cliente)
                .orElseThrow();

        return new SaldoResponse(billetera.getSaldo(), cliente.getNombres());
    }
}
