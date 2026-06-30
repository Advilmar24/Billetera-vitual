package com.banco.cartera.repository;

import com.banco.cartera.entity.Billetera;
import com.banco.cartera.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;

/**
 * Repositorio de acceso a datos para la entidad {@link Billetera}.
 * Proporciona métodos CRUD estándar y consultas personalizadas con control de concurrencia.
 */
@Repository
public interface BilleteraRepository extends JpaRepository<Billetera, Long> {

    /**
     * Recupera una billetera virtual asociada a un cliente de forma simple (lectura estándar).
     *
     * @param cliente Entidad cliente propietaria de la billetera.
     * @return {@link Optional} que contiene la billetera del cliente si existe.
     */
    Optional<Billetera> findByCliente(Cliente cliente);

    /**
     * Recupera una billetera virtual aplicando un bloqueo de escritura pesimista (SELECT ... FOR UPDATE).
     * <p>Este método es crítico para operaciones concurrentes (recargas, pagos) ya que bloquea el registro correspondiente
     * a nivel de base de datos para impedir que otros hilos modifiquen el saldo al mismo tiempo, evitando el problema de
     * la actualización perdida (lost update) y condiciones de carrera.</p>
     *
     * @param cliente Entidad cliente propietaria de la billetera.
     * @return {@link Optional} con la billetera del cliente bloqueada para actualización segura.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Billetera b WHERE b.cliente = :cliente")
    Optional<Billetera> findByClienteWithLock(Cliente cliente);
}
