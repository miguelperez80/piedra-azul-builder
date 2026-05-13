package com.piedraazul.citas.dto;

public class CitaResponseDTO {
    private Long id;
    private PacienteDTO paciente;
    private String fechaHora;
    private String motivo;
    private String estado;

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
