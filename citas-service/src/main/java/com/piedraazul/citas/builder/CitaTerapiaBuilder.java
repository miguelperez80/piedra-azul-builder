package com.piedraazul.citas.builder;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 * PATRÓN BUILDER — Implementación concreta: Terapia Alternativa
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * Construye una Cita de tipo TERAPIA, propia del modelo de negocio de la
 * Clínica Piedra Azul (medicina alternativa y bienestar natural).
 * Las sesiones de terapia se confirman automáticamente al agendarse,
 * ya que el terapeuta disponible se asigna en el momento del agendamiento.
 *
 * Uso:
 *   Cita cita = new CitaTerapiaBuilder()
 *       .conPacienteId(2L)
 *       .conFechaHora("2026-07-12T15:00:00")
 *       .conMotivo("Acupuntura — sesión inicial")
 *       .conProfesional("Terapeuta Ruiz")
 *       .conEstadoInicial()
 *       .aplicarReglasNegocio()
 *       .build();
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class CitaTerapiaBuilder extends CitaBuilder {

    public CitaTerapiaBuilder() {
        this.tipoCita = "TERAPIA";
    }

    /**
     * Las terapias se agendan directamente como CONFIRMADAS
     * porque el terapeuta queda asignado en el mismo acto de agendamiento.
     */
    @Override
    public CitaTerapiaBuilder conEstadoInicial() {
        this.estado = "CONFIRMADA";
        return this;
    }

    /**
     * Regla de negocio de terapia:
     * el campo profesional es obligatorio para este tipo de cita.
     */
    @Override
    public CitaTerapiaBuilder aplicarReglasNegocio() {
        if (this.profesional == null || this.profesional.isBlank()) {
            throw new IllegalStateException(
                "Una cita de TERAPIA requiere un profesional (terapeuta) asignado.");
        }
        if (this.motivo == null || this.motivo.isBlank()) {
            this.motivo = "Sesión de terapia alternativa";
        }
        return this;
    }
}
