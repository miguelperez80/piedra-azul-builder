package com.piedraazul.citas.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO de entrada para crear una cita.
 * Similar al body de "add booking" en el ejemplo Postman.
 *
 * El campo tipoCita determina qué Builder concreto usará CitaService:
 *   - "CONSULTA"  → CitaConsultaBuilder  (estado PENDIENTE, motivo opcional)
 *   - "TERAPIA"   → CitaTerapiaBuilder   (estado CONFIRMADA, profesional obligatorio)
 *   - "URGENCIA"  → CitaUrgenciaBuilder  (estado CONFIRMADA, fechaHora opcional)
 */
public class CitaRequestDTO {

    @NotNull(message = "El id del paciente es obligatorio")
    private Long pacienteId;

    // Para URGENCIA la fechaHora puede omitirse; el Builder usará LocalDateTime.now()
    private String fechaHora;   // formato ISO: "2025-07-10T09:00:00"

    private String motivo;

    /**
     * Tipo de cita. Controla el Builder a utilizar.
     * Valores válidos: CONSULTA | TERAPIA | URGENCIA
     * Si se omite, se asume CONSULTA (compatibilidad retroactiva).
     */
    private String tipoCita = "CONSULTA";

    /** Profesional asignado. Obligatorio para TERAPIA. */
    private String profesional;

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getTipoCita() { return tipoCita; }
    public void setTipoCita(String tipoCita) { this.tipoCita = tipoCita; }

    public String getProfesional() { return profesional; }
    public void setProfesional(String profesional) { this.profesional = profesional; }
}
