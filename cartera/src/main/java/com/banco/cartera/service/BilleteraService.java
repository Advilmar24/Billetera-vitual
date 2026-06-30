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

/**
 * Servicio central encargado de la lógica transaccional de las billeteras virtuales.
 * Administra las operaciones de recarga de saldo, inicio de pago mediante tokens OTP de dos fases,
 * confirmación y cobro de transacciones, y consultas de saldo actual.
 * 
 * <p><b>Estrategia de Concurrencia y Consistencia:</b></p>
 * <p>Para evitar condiciones de carrera (race conditions) durante recargas y débitos simultáneos sobre la misma billetera,
 * este servicio emplea bloqueo pesimista en base de datos ({@code LockModeType.PESSIMISTIC_WRITE}) al obtener la billetera
 * mediante el método {@code findByClienteWithLock}. Esto garantiza que la actualización del saldo sea completamente serializable
 * y segura ante transacciones concurrentes.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BilleteraService {

    private final BilleteraRepository billeteraRepository;
    private final TransaccionPendienteRepository transaccionRepository;
    private final ClienteService clienteService;
    private final EmailService emailService;

    /**
     * Incrementa el saldo de la billetera virtual asociada al cliente indicado.
     * 
     * <p><b>Reglas de Negocio:</b></p>
     * <ul>
     *   <li>El cliente debe existir y coincidir en número de documento y celular.</li>
     *   <li>Se aplica bloqueo pesimista de escritura sobre la billetera para evitar inconsistencias de saldo concurrentes.</li>
     *   <li>Existe un límite de frecuencia: no se permite más de una recarga cada 5 minutos.</li>
     * </ul>
     *
     * @param request Datos de la recarga (documento, celular, valor).
     * @throws RecargaMuyFrecuenteException si el cliente intenta realizar una recarga en un intervalo menor a 5 minutos desde la última.
     */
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

    /**
     * Inicia la primera fase de una transacción de pago.
     * 
     * <p>Valida la existencia del cliente, verifica que la billetera posea saldo suficiente para cubrir el cobro,
     * genera un código OTP aleatorio de 6 dígitos junto con un identificador de sesión UUID (sessionId),
     * registra la transacción con estado {@link EstadoTransaccion#PENDIENTE} y una validez de 15 minutos,
     * y despacha el token OTP al correo electrónico registrado del cliente.</p>
     *
     * @param request Datos del pago solicitado (documento, celular, valor).
     * @return Objeto {@link PagoIniciadoResponse} con el ID de sesión asignado e instrucciones para el cliente.
     * @throws SaldoInsuficienteException si el saldo actual de la billetera es menor al valor de la compra.
     */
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

    /**
     * Completa y procesa la segunda fase del pago (confirmación).
     * 
     * <p>Busca la transacción pendiente por su ID de sesión. Valida que la sesión exista y esté activa,
     * que la transacción no haya superado su tiempo límite de expiración (15 minutos) y que el token OTP
     * provisto coincida exactamente con el guardado en base de datos.
     * Posteriormente, adquiere un bloqueo pesimista sobre la billetera del cliente, re-verifica el saldo
     * para asegurar su disponibilidad, descuenta el importe de la compra y actualiza el estado de la transacción
     * a {@link EstadoTransaccion#COMPLETADA}.</p>
     *
     * @param request Datos para la confirmación de pago (sessionId, token).
     * @throws TransaccionNotFoundException si el sessionId no existe o no corresponde a una transacción pendiente.
     * @throws TransaccionExpiradaException si han transcurrido más de 15 minutos desde el inicio del pago.
     * @throws TokenInvalidoException si el código OTP ingresado es incorrecto.
     * @throws SaldoInsuficienteException si al momento de realizar el débito ya no hay saldo disponible.
     */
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

    /**
     * Consulta y expone de forma directa el saldo disponible de una billetera virtual.
     *
     * @param request Parámetros de consulta (documento de identidad y número de celular del titular).
     * @return {@link SaldoResponse} que contiene el valor del saldo disponible y el nombre del cliente titular.
     */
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
