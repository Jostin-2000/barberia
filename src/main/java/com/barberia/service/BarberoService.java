package com.barberia.service;

import com.barberia.dto.BarberoRequest;
import com.barberia.exception.NoEncontradoException;
import com.barberia.exception.ReglaNegocioException;
import com.barberia.model.Barbero;
import com.barberia.repository.BarberoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ============================================================
 *  CAPA SERVICE (lógica de negocio)
 * ============================================================
 * ¿Qué es?  Las clases donde viven las REGLAS del negocio.
 * ¿Para qué sirve?  Es el intermediario entre el controller y el repository:
 *
 *   Navegador -> Controller -> SERVICE -> Repository -> PostgreSQL
 *
 *   - El controller solo recibe la petición y responde (no decide nada).
 *   - El repository solo guarda y busca (no decide nada).
 *   - El SERVICE decide: "¿esta hora está libre?", "¿el horario es válido?"...
 *   Así las reglas están en un solo lugar y se pueden reutilizar y probar.
 *
 * @Service = Spring crea UN objeto de esta clase y lo entrega a quien lo pida
 *            (por ejemplo, al BarberoController).
 * @Transactional = todo el método es una sola operación en la base de datos:
 *            si algo falla a la mitad, se deshace todo (rollback).
 *            readOnly = true avisa que solo se lee: es un poco más rápido.
 */
@Service
public class BarberoService {

    private final BarberoRepository barberoRepository;

    // Inyección de dependencias: Spring nos pasa el repository ya listo
    public BarberoService(BarberoRepository barberoRepository) {
        this.barberoRepository = barberoRepository;
    }

    /**
     * @param incluirInactivos true en la página de gestión, false en la de reservas
     */
    @Transactional(readOnly = true)
    public List<Barbero> listar(boolean incluirInactivos) {
        return incluirInactivos
                ? barberoRepository.findAllByOrderByNombreAsc()
                : barberoRepository.findByActivoTrueOrderByNombreAsc();
    }

    @Transactional
    public Barbero crear(BarberoRequest datos) {
        validarHorario(datos);
        return barberoRepository.save(new Barbero(datos.nombre().trim(), limpiar(datos.especialidad()),
                datos.horaInicio(), datos.horaFin()));
    }

    /**
     * Editar: buscamos la entidad, cambiamos sus datos y LISTO.
     * No llamamos a save(): dentro de @Transactional, JPA detecta que el objeto cambió
     * ("dirty checking") y hace el UPDATE automáticamente al terminar el método.
     */
    @Transactional
    public Barbero actualizar(Long id, BarberoRequest datos) {
        validarHorario(datos);
        Barbero barbero = buscar(id);
        barbero.actualizar(datos.nombre().trim(), limpiar(datos.especialidad()),
                datos.horaInicio(), datos.horaFin());
        return barbero;
    }

    /** Activar o desactivar. Un barbero desactivado deja de aparecer en las reservas. */
    @Transactional
    public Barbero cambiarActivo(Long id, boolean activo) {
        Barbero barbero = buscar(id);
        barbero.setActivo(activo);
        return barbero;
    }

    /** Regla: la salida debe ser después de la entrada. */
    private void validarHorario(BarberoRequest datos) {
        if (!datos.horaFin().isAfter(datos.horaInicio())) {
            throw new ReglaNegocioException("La hora de salida debe ser después de la hora de entrada");
        }
    }

    /**
     * findById devuelve un Optional. orElseThrow: si está vacío, lanza la excepción
     * (que ManejadorErrores convierte en un 404 con este mensaje).
     */
    private Barbero buscar(Long id) {
        return barberoRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el barbero " + id));
    }

    /** Convierte "" o "   " en null para no guardar textos vacíos. */
    private static String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
