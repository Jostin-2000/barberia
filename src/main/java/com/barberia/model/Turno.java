package com.barberia.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * ENTIDAD Turno -> tabla "turnos". Es la tabla central del sistema:
 * une a un CLIENTE con un BARBERO para un SERVICIO, en una fecha y hora.
 *
 *   clientes ──< turnos >── barberos
 *                  │
 *                  └──> servicios
 *  ("──<" = uno a muchos: un cliente puede tener muchos turnos)
 */
@Entity
@Table(name = "turnos")
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne = MUCHOS turnos pertenecen a UN cliente.
    // En la tabla se guarda solo el id del cliente en la columna "cliente_id" (@JoinColumn).
    // optional = false -> todo turno DEBE tener cliente.
    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "barbero_id", nullable = false)
    private Barbero barbero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime horaInicio;

    // Se calcula: horaInicio + duración del servicio. Se guarda para buscar choques fácilmente.
    @Column(nullable = false)
    private LocalTime horaFin;

    // Copia del precio al reservar: si mañana el servicio sube, este turno mantiene su precio
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    // @Enumerated(STRING) guarda el texto "RESERVADO" en la tabla.
    // (Sin esto guardaría un número 0, 1, 2... y si alguien reordena el enum, se dañan los datos)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTurno estado = EstadoTurno.RESERVADO;

    // Comentario del cliente: "degradado bajo", "llego 5 min tarde"...
    @Column(length = 150)
    private String nota;

    @Column(nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    protected Turno() {
    }

    /**
     * Crea un turno nuevo. La hora de fin y el precio NO se reciben:
     * se calculan aquí a partir del servicio, para que nadie pueda enviar un precio falso.
     */
    public Turno(Cliente cliente, Barbero barbero, Servicio servicio,
                 LocalDate fecha, LocalTime horaInicio, String nota) {
        this.cliente = cliente;
        this.barbero = barbero;
        this.servicio = servicio;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaInicio.plusMinutes(servicio.getDuracionMinutos());
        this.precio = servicio.getPrecio();
        this.nota = nota;
    }

    /**
     * ¿Este turno se cruza con el horario [inicio, fin)?
     * Dos intervalos se cruzan si cada uno empieza antes de que el otro termine.
     *
     * Ejemplo con un turno de 10:00 a 10:30:
     *   10:15–10:45 -> SÍ se cruza (empieza antes de las 10:30)
     *   10:30–11:00 -> NO se cruza (empieza justo cuando el otro termina)
     *   09:30–10:00 -> NO se cruza (termina justo cuando el otro empieza)
     */
    public boolean seCruzaCon(LocalTime inicio, LocalTime fin) {
        return horaInicio.isBefore(fin) && inicio.isBefore(horaFin);
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Barbero getBarbero() { return barbero; }
    public Servicio getServicio() { return servicio; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public BigDecimal getPrecio() { return precio; }
    public EstadoTurno getEstado() { return estado; }
    public void setEstado(EstadoTurno estado) { this.estado = estado; }
    public String getNota() { return nota; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
