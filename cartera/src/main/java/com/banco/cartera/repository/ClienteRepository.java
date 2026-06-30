package com.banco.cartera.repository;

import com.banco.cartera.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByDocumento(String documento);

    Optional<Cliente> findByDocumentoAndCelular(String documento, String celular);

    boolean existsByDocumento(String documento);

    boolean existsByEmail(String email);
}