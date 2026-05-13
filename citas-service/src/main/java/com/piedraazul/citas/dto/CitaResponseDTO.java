package com.piedraazul.citas.dto;

/**
 * DTO de salida con información completa de la cita,
 * incluyendo datos del paciente obtenidos síncronamente.
 */
public class CitaResponseDTO {

    private Long id;
    private PacienteDTO paciente;   // datos traídos de pacientes-service
    private String fechaHora;
    private String motivo;
    private String estado;

    public CitaResponseDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PacienteDTO getPaciente() { return paciente; }
    public void setPaciente(PacienteDTO paciente) { this.paciente = paciente; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
