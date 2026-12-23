package com.barberia.service;

import com.barberia.dto.ServicioRequest;
import com.barberia.exception.NoEncontradoException;
import com.barberia.model.Servicio;
import com.barberia.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de los servicios de la barbería (corte, barba...).
 * La explicación completa de la capa SERVICE está en BarberoService.
 */
@Service
public class ServicioService {

    private final ServicioRepository servicioRepository;

    public ServicioService(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    @Transactional(readOnly = true)
    public List<Servicio> listar(boolean incluirInactivos) {
        return incluirInactivos
                ? servicioRepository.findAllByOrderByNombreAsc()
                : servicioRepository.findByActivoTrueOrderByPrecioAsc();
    }

    @Transactional
    public Servicio crear(ServicioRequest datos) {
        return servicioRepository.save(new Servicio(datos.nombre().trim(), datos.duracionMinutos(),
                datos.precio(), limpiar(datos.descripcion())));
    }

    /**
     * Cambiar precio o duración NO afecta a los turnos ya reservados:
     * cada turno guardó su propio precio y su hora de fin.
     */
    @Transactional
    public Servicio actualizar(Long id, ServicioRequest datos) {
        Servicio servicio = buscar(id);
        servicio.actualizar(datos.nombre().trim(), datos.duracionMinutos(), datos.precio(),
                limpiar(datos.descripcion()));
        return servicio;
    }

    @Transactional
    public Servicio cambiarActivo(Long id, boolean activo) {
        Servicio servicio = buscar(id);
        servicio.setActivo(activo);
        return servicio;
    }

    private Servicio buscar(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el servicio " + id));
    }

    private static String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
