package com.piedraazul.citas.entity;

import jakarta.persistence.*;

/**
 * Entidad Cita.
 * Solo guarda el pacienteId (clave foránea lógica).
 * Los datos completos del paciente se obtienen en tiempo de consulta
 * vía llamada síncrona a pacientes-service.
 */
@Entity
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long pacienteId;    // referencia lógica, no FK real

    @Column(nullable = false)
    private String fechaHora;   // ISO 8601

    private String motivo;

    @Column(nullable = false)
    private String estado;      // PENDIENTE, CONFIRMADA, CANCELADA, REALIZADA

    public Cita() {}

    public Cita(Long pacienteId, String fechaHora, String motivo, String estado) {
        this.pacienteId = pacienteId;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
