package com.piedraazul.pacientes.dto;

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
                       String telefono, String genero, String fechaNacimiento, String correo) {
        this.id = id; this.nombres = nombres; this.apellidos = apellidos;
        this.dni = dni; this.telefono = telefono; this.genero = genero;
        this.fechaNacimiento = fechaNacimiento; this.correo = correo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombres() { return nombres; }
    public void setNombres(String n) { this.nombres = n; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String a) { this.apellidos = a; }
    public String getDni() { return dni; }
    public void setDni(String d) { this.dni = d; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String t) { this.telefono = t; }
    public String getGenero() { return genero; }
    public void setGenero(String g) { this.genero = g; }
    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String f) { this.fechaNacimiento = f; }
    public String getCorreo() { return correo; }
    public void setCorreo(String c) { this.correo = c; }
}
