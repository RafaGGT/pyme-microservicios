package com.rggt.pymes.customerservice.domain.cliente.repository;

import com.rggt.pymes.customerservice.domain.cliente.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByDocumentoIdentidad(String documentoIdentidad);
    boolean existsByDocumentoIdentidad(String documentoIdentidad);
    boolean existsByEmail(String email);
    List<Cliente> findByActivoTrue();
}