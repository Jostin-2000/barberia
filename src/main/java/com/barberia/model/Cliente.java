package com.barberia.model;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * ENTIDAD Cliente -> tabla "clientes".
 * El cliente no necesita registrarse: al reservar escribe nombre y teléfono,
 * y si el teléfono ya existe se reutiliza el mismo cliente.
 * El TELÉFONO funciona como su identificador para consultar o cancelar turnos.
 */
@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    // unique = true crea un índice ÚNICO: PostgreSQL rechaza dos clientes con el mismo teléfono
    @Column(nullable = false, unique = true, length = 10)
    private String telefono;

    @Column(nullable = false)
    private LocalDate registradoEl = LocalDate.now();

    protected Cliente() {
    }

    public Cliente(String nombre, String telefono) {
        this.nombre = nombre;
        this.telefono = telefono;
    }

    /** Si el cliente vuelve y escribe su nombre distinto, guardamos el más reciente. */
    public void actualizarNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public LocalDate getRegistradoEl() { return registradoEl; }
}
