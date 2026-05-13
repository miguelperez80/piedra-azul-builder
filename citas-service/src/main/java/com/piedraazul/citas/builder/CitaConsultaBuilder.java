package com.piedraazul.citas.builder;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 * PATRÓN BUILDER — Implementación concreta: Consulta Médica
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * Construye una Cita de tipo CONSULTA con estado inicial PENDIENTE.
 * Las consultas son el tipo más común en la Clínica Piedra Azul;
 * requieren confirmación posterior por parte del profesional.
 *
 * Uso:
 *   Cita cita = new CitaConsultaBuilder()
 *       .conPacienteId(1L)
 *       .conFechaHora("2026-07-10T09:00:00")
 *       .conMotivo("Control mensual")
 *       .conProfesional("Dr. Gómez")
 *       .conEstadoInicial()
 *       .aplicarReglasNegocio()
 *       .build();
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class CitaConsultaBuilder extends CitaBuilder {

    public CitaConsultaBuilder() {
        // El tipo se fija en el constructor; nunca lo cambia el cliente
        this.tipoCita = "CONSULTA";
    }

    /**
     * Las consultas comienzan en PENDIENTE: esperan confirmación del agendador.
     */
    @Override
    public CitaConsultaBuilder conEstadoInicial() {
        this.estado = "PENDIENTE";
        return this;
    }

    /**
     * Regla de negocio específica de consulta:
     * si no se indicó motivo, se asigna el texto por defecto.
     */
    @Override
    public CitaConsultaBuilder aplicarReglasNegocio() {
        if (this.motivo == null || this.motivo.isBlank()) {
            this.motivo = "Consulta general";
        }
        return this;
    }
}
