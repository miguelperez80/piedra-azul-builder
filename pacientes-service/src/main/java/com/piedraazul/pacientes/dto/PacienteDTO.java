package com.piedraazul.pacientes.dto;

/**
 * DTO para transferir datos de Paciente entre microservicios.
 * Se usa en respuestas REST y en mensajes asíncronos.
 */
public class PacienteDTO {

    private Long id;
    private String nombres;
    private String apellidos;
    private String dni;
    private String telefono;
    private String genero;
    private String fechaNacimiento;
    private String correo;

    public PacienteDTO() {}

    public PacienteDTO(Long id, String nombres, String apellidos, String dni,
                       String telefono, String genero,
                       String fechaNacimiento, String correo) {
        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dni = dni;
        this.telefono = telefono;
        this.genero = genero;
        this.fechaNacimiento = fechaNacimiento;
        this.correo = correo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
}
