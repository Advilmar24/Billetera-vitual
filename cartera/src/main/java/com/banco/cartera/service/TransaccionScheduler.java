package com.banco.cartera.service;

import com.banco.cartera.repository.TransaccionPendienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransaccionScheduler {

    private final TransaccionPendienteRepository transaccionRepository;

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
