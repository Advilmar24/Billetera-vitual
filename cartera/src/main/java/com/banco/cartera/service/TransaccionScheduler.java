package com.banco.cartera.service;

import com.banco.cartera.repository.TransaccionPendienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Programador de tareas en segundo plano para el mantenimiento del estado de las transacciones.
 * Se encarga de limpiar periódicamente los registros de pagos inconclusos que hayan expirado.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransaccionScheduler {

    private final TransaccionPendienteRepository transaccionRepository;

    /**
     * Tarea programada que se ejecuta cada 5 minutos.
     * Busca en la base de datos todas las transacciones iniciadas que sigan en estado {@code PENDIENTE}
     * pero cuya hora de expiración haya sido superada, marcándolas con el estado {@code EXPIRADA}.
     */
    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void expirarTransaccionesVencidas() {
        int cantidad = transaccionRepository
                .expirarTransaccionesVencidas(LocalDateTime.now());

        if (cantidad > 0) {
            log.info("Transacciones expiradas automáticamente: {}", cantidad);
        }
    }
}
