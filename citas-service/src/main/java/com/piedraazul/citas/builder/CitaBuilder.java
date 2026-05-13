package com.piedraazul.citas.builder;

import com.piedraazul.citas.entity.Cita;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 * PATRÓN BUILDER — Clase abstracta base
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * Define el contrato (interfaz) que todo Builder de Cita debe cumplir.
 * Aplica el principio de SEPARACIÓN DE RESPONSABILIDADES (SRP): esta clase
 * solo conoce los pasos de construcción, no la lógica de negocio.
 *
 * Ventajas frente a new Cita(...) directo:
 *  - Permite construir objetos complejos paso a paso.
 *  - Facilita agregar nuevos tipos de cita (Consulta, Terapia, Urgencia) sin
 *    modificar el cliente que los usa (principio OCP).
 *  - Centraliza la validación y los valores por defecto en un solo lugar.
 *
 * Clases concretas que la extienden:
 *  - CitaConsultaBuilder   → cita de consulta médica general
 *  - CitaTerapiaBuilder    → cita de terapia alternativa
 *  - CitaUrgenciaBuilder   → cita de atención urgente (estado CONFIRMADA)
 * ─────────────────────────────────────────────────────────────────────────────
 */
public abstract class CitaBuilder {

    // Estado interno compartido por todas las subclases
    protected Long    pacienteId;
    protected String  fechaHora;
    protected String  motivo;
    protected String  estado;
    protected String  tipoCita;     // campo adicional que enriquece la entidad via motivo compuesto
    protected String  profesional;  // nombre del profesional asignado

    // ── Pasos de construcción comunes ─────────────────────────────────────────

    /**
     * Paso 1: asignar el paciente.
     * Retorna 'this' para habilitar la API fluida (method chaining).
     */
    public CitaBuilder conPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
        return this;
    }

    /**
     * Paso 2: asignar la fecha y hora en formato ISO-8601.
     * Ejemplo: "2026-06-15T10:00:00"
     */
    public CitaBuilder conFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
        return this;
    }

    /**
     * Paso 3: asignar el motivo de la cita.
     */
    public CitaBuilder conMotivo(String motivo) {
        this.motivo = motivo;
        return this;
    }

    /**
     * Paso 4: asignar el profesional responsable.
     */
    public CitaBuilder conProfesional(String profesional) {
        this.profesional = profesional;
        return this;
    }

    // ── Pasos específicos que cada subclase implementa ────────────────────────

    /**
     * Establece el estado inicial de la cita según el tipo.
     * Cada subclase define su propio comportamiento.
     */
    public abstract CitaBuilder conEstadoInicial();

    /**
     * Aplica reglas específicas del tipo de cita
     * (prioridad, validaciones adicionales, etc.).
     */
    public abstract CitaBuilder aplicarReglasNegocio();

    // ── Producto final ────────────────────────────────────────────────────────

    /**
     * Método terminal: valida los campos obligatorios y construye el objeto Cita.
     * Lanza IllegalStateException si falta algún campo requerido.
     *
     * @return entidad Cita lista para persistir
     */
    public Cita build() {
        validar();

        // El motivo compuesto incluye el tipo de cita y el profesional
        String motivoFinal = construirMotivoFinal();

        return new Cita(pacienteId, fechaHora, motivoFinal, estado);
    }

    // ── Helpers privados ──────────────────────────────────────────────────────

    private void validar() {
        if (pacienteId == null) {
            throw new IllegalStateException("Builder: pacienteId es obligatorio.");
        }
        if (fechaHora == null || fechaHora.isBlank()) {
            throw new IllegalStateException("Builder: fechaHora es obligatoria.");
        }
        if (estado == null || estado.isBlank()) {
            throw new IllegalStateException("Builder: estado no fue establecido (llamar conEstadoInicial()).");
        }
    }

    private String construirMotivoFinal() {
        StringBuilder sb = new StringBuilder();
        if (tipoCita != null) {
            sb.append("[").append(tipoCita).append("] ");
        }
        if (motivo != null && !motivo.isBlank()) {
            sb.append(motivo);
        }
        if (profesional != null && !profesional.isBlank()) {
            sb.append(" — Prof: ").append(profesional);
        }
        return sb.toString().trim();
    }
}
