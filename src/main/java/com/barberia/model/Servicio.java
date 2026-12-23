package com.barberia.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * ENTIDAD Servicio -> tabla "servicios".
 * Lo que ofrece la barbería: corte, barba, degradado...
 * La DURACIÓN es clave: con ella se calcula a qué hora termina cada turno
 * y qué horas quedan libres.
 */
@Entity
@Table(name = "servicios")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    // Cuántos minutos ocupa en la agenda del barbero
    @Column(nullable = false)
    private Integer duracionMinutos;

    // BigDecimal para dinero: double comete errores con decimales (0.1 + 0.2 = 0.30000000000000004).
    // precision = 10 dígitos en total, scale = 2 decimales -> NUMERIC(10,2)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(length = 200)
    private String descripcion;

    // Un servicio desactivado ya no se puede reservar, pero sigue en los turnos antiguos
    @Column(nullable = false)
    private boolean activo = true;

    protected Servicio() {
    }

    public Servicio(String nombre, Integer duracionMinutos, BigDecimal precio, String descripcion) {
        actualizar(nombre, duracionMinutos, precio, descripcion);
    }

    public void actualizar(String nombre, Integer duracionMinutos, BigDecimal precio, String descripcion) {
        this.nombre = nombre;
        this.duracionMinutos = duracionMinutos;
        this.precio = precio;
        this.descripcion = descripcion;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Integer getDuracionMinutos() { return duracionMinutos; }
    public BigDecimal getPrecio() { return precio; }
    public String getDescripcion() { return descripcion; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
