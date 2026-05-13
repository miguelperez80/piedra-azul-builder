package com.piedraazul.citas.messaging;

import java.time.LocalDateTime;

/**
 * Payload del evento publicado por pacientes-service
 * cuando se registra un nuevo paciente.
 *
 * citas-service lo consume para mantener una caché local
 * de pacientes y NO necesitar llamadas síncronas.
 */
public class PacienteEventoDTO {

    private Long pacienteId;
    private String nombres;
    private String apellidos;
    private String dni;
    private String correo;
    private String telefono;
    private String tipoEvento;   // "PACIENTE_REGISTRADO"
    private LocalDateTime timestamp;

    public PacienteEventoDTO() {}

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

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
