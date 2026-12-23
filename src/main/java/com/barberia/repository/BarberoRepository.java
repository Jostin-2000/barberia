package com.barberia.repository;

import com.barberia.model.Barbero;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 *  CAPA REPOSITORY
 * ============================================================
 * ¿Qué es?  Una INTERFAZ que habla con la base de datos. No escribimos la clase que la
 *           implementa: Spring Data la crea sola al arrancar.
 * ¿Para qué sirve?  Para guardar, buscar, actualizar y borrar sin escribir SQL.
 *
 * Al extender JpaRepository<Barbero, Long> (Entidad, tipo del Id) ya tenemos GRATIS:
 *   save(barbero)     -> INSERT o UPDATE
 *   findById(id)      -> SELECT ... WHERE id = ?   (devuelve Optional)
 *   findAll()         -> SELECT * FROM barberos
 *   count(), deleteById(id), existsById(id)...
 *
 * Y podemos declarar métodos con nombres especiales ("query methods"):
 * Spring LEE el nombre y genera el SQL. Por ejemplo:
 *   findByActivoTrueOrderByNombreAsc
 *   = SELECT * FROM barberos WHERE activo = true ORDER BY nombre ASC
 * Si el nombre está mal escrito (por ejemplo "finBy..."), la aplicación NO arranca.
 */
public interface BarberoRepository extends JpaRepository<Barbero, Long> {

    // Solo los barberos que atienden (para la página de reservas)
    List<Barbero> findByActivoTrueOrderByNombreAsc();

    // Todos, incluidos los desactivados (para la página de gestión)
    List<Barbero> findAllByOrderByNombreAsc();

    /**
     * Busca un barbero y lo BLOQUEA hasta que termine la transacción.
     *
     * ¿Para qué?  Imagina dos clientes que reservan con el mismo barbero, a la misma hora,
     * en el mismo segundo. Sin bloqueo, los dos verían la hora libre y se guardarían
     * DOS turnos cruzados.
     * Con @Lock(PESSIMISTIC_WRITE) PostgreSQL ejecuta "SELECT ... FOR UPDATE":
     * el segundo cliente ESPERA a que el primero termine; cuando por fin entra,
     * ya ve el turno del primero y recibe el mensaje "ese horario acaba de ser tomado".
     *
     * @Query permite escribir la consulta a mano en JPQL (se usan nombres de CLASES
     * y atributos Java, no de tablas). :id se reemplaza por el parámetro @Param("id").
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Barbero b where b.id = :id")
    Optional<Barbero> bloquearPorId(@Param("id") Long id);
}
