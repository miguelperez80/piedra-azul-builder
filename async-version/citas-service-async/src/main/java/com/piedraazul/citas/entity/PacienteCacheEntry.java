package com.piedraazul.citas.entity;

import jakarta.persistence.*;

/**
 * Caché local de datos de pacientes en citas-service.
 *
 * En la arquitectura asíncrona, este servicio NO llama a
 * pacientes-service al momento de consultar una cita.
 * En cambio, mantiene una copia local actualizada por eventos.
 *
 * Patrón: CQRS / Event-Driven Cache
 */
@Entity
@Table(name = "pacientes_cache")
public class PacienteCacheEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long pacienteId;

    private String nombres;
    private String apellidos;
    private String dni;
    private String correo;
    private String telefono;

    public PacienteCacheEntry() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
