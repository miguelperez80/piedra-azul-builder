package com.piedraazul.citas.messaging;

import java.time.LocalDateTime;

/**
 * Payload del evento que citas-service publica en RabbitMQ.
 * Representa una cita agendada o cancelada.
 *
 * Nota: este objeto se serializa a JSON y viaja por el broker.
 * El campo 'tipoEvento' permite que el consumidor distinga el tipo.
 */
public class CitaEventoDTO {

    private Long citaId;
    private Long pacienteId;
    private String pacienteNombre;
    private String pacienteCorreo;
    private String fechaHora;
    private String motivo;
    private String estado;
    private String tipoEvento;   // "CITA_AGENDADA" | "CITA_CANCELADA"
    private LocalDateTime timestamp;

    public CitaEventoDTO() {}

    public CitaEventoDTO(Long citaId, Long pacienteId, String pacienteNombre,
                         String pacienteCorreo, String fechaHora, String motivo,
                         String estado, String tipoEvento) {
        this.citaId = citaId;
        this.pacienteId = pacienteId;
        this.pacienteNombre = pacienteNombre;
        this.pacienteCorreo = pacienteCorreo;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.estado = estado;
        this.tipoEvento = tipoEvento;
        this.timestamp = LocalDateTime.now();
    }

    public Long getCitaId() { return citaId; }
    public void setCitaId(Long citaId) { this.citaId = citaId; }

    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }

    public String getPacienteNombre() { return pacienteNombre; }
    public void setPacienteNombre(String pacienteNombre) { this.pacienteNombre = pacienteNombre; }

    public String getPacienteCorreo() { return pacienteCorreo; }
    public void setPacienteCorreo(String pacienteCorreo) { this.pacienteCorreo = pacienteCorreo; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
