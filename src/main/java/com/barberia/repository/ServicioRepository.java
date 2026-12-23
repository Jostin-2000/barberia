package com.barberia.repository;

import com.barberia.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de servicios. Ver la explicación completa de esta capa en BarberoRepository.
 */
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    // SELECT * FROM servicios WHERE activo = true ORDER BY precio ASC
    List<Servicio> findByActivoTrueOrderByPrecioAsc();

    // Todos, para la página de gestión
    List<Servicio> findAllByOrderByNombreAsc();
}
