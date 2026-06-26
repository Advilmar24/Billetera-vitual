package com.banco.cartera.repository;

import com.banco.cartera.entity.EstadoTransaccion;
import com.banco.cartera.entity.TransaccionPendiente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TransaccionPendienteRepository extends JpaRepository<TransaccionPendiente, Long> {

        Optional<TransaccionPendiente> findBySessionIdAndEstado(String sessionId, EstadoTransaccion estado);

        @Modifying
        @Query("""
                        UPDATE TransaccionPendiente t
                        SET t.estado = 'EXPIRADA'
                        WHERE t.estado = 'PENDIENTE'
                        AND t.expiracion < :ahora
                        """)
        int expirarTransaccionesVencidas(LocalDateTime ahora);
}