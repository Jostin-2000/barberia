package com.barberia.model;

import jakarta.persistence.*;

import java.time.LocalTime;

/**
 * ENTIDAD Barbero -> tabla "barberos".
 * Guarda quién atiende y en qué horario trabaja cada día.
 *
 * @Entity  le dice a JPA/Hibernate: "esta clase es una tabla". Sin esta anotación,
 *          Hibernate la ignora y el Repository no funcionaría.
 * @Table   permite elegir el nombre de la tabla (si no, se llamaría "barbero").
 */
@Entity
@Table(name = "barberos")
public class Barbero {

    // @Id = esta es la clave primaria (el número que identifica cada fila).
    // @GeneratedValue(IDENTITY) = PostgreSQL pone el número solo: 1, 2, 3...
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column configura la columna: nullable = false -> NOT NULL (obligatorio),
    // length = 60 -> VARCHAR(60)
    @Column(nullable = false, length = 60)
    private String nombre;

    // Sin nullable = false: es opcional (puede quedar vacío)
    @Column(length = 80)
    private String especialidad;

    // LocalTime guarda solo la hora (09:00), sin fecha. En PostgreSQL es tipo TIME.
    @Column(nullable = false)
    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFin;

    // En vez de borrar al barbero (y perder sus turnos pasados), se desactiva
    @Column(nullable = false)
    private boolean activo = true;

    /**
     * Constructor vacío: JPA lo necesita para crear el objeto cuando lee una fila.
     * Es "protected" para que nosotros no lo usemos por error y creemos barberos sin datos.
     */
    protected Barbero() {
    }

    /** Constructor que usamos nosotros para crear un barbero nuevo. */
    public Barbero(String nombre, String especialidad, LocalTime horaInicio, LocalTime horaFin) {
        actualizar(nombre, especialidad, horaInicio, horaFin);
    }

    /** Cambia los datos (se reutiliza al crear y al editar, así no se repite código). */
    public void actualizar(String nombre, String especialidad, LocalTime horaInicio, LocalTime horaFin) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    // ---------- Getters: permiten LEER los atributos privados ----------
    // Jackson (la librería que crea el JSON) también usa los getters:
    // getNombre() se convierte en "nombre" dentro del JSON.
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEspecialidad() { return especialidad; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public boolean isActivo() { return activo; }   // para boolean el getter empieza con "is"
    public void setActivo(boolean activo) { this.activo = activo; }
}
