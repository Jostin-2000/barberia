package com.barberia.repository;

import com.barberia.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository de clientes.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * SELECT * FROM clientes WHERE telefono = ?
     * Devuelve Optional porque puede que NO exista: Optional obliga a decidir qué hacer
     * en ese caso (crear uno nuevo, lanzar un error...) y evita el NullPointerException.
     */
    Optional<Cliente> findByTelefono(String telefono);
}
