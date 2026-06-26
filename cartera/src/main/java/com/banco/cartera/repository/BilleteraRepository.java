package com.banco.cartera.repository;

import com.banco.cartera.entity.Billetera;
import com.banco.cartera.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface BilleteraRepository extends JpaRepository<Billetera, Long> {

    Optional<Billetera> findByCliente(Cliente cliente);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Billetera b WHERE b.cliente = :cliente")
    Optional<Billetera> findByClienteWithLock(Cliente cliente);
}
