package com.piedraazul.citas.dto;

import jakarta.validation.constraints.NotNull;

public class CitaRequestDTO {
    @NotNull(message = "El id del paciente es obligatorio")
    private Long pacienteId;
    @NotNull(message = "La fecha y hora es obligatoria")
    private String fechaHora;
    private String motivo;

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
