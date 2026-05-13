package com.piedraazul.citas.builder;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 * PATRÓN BUILDER — Implementación concreta: Atención de Urgencia
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * Construye una Cita de tipo URGENCIA con prioridad máxima.
 * Las urgencias se confirman y se marcan con alta prioridad de forma
 * automática; además fuerzan la fecha y hora al momento de creación
 * si el cliente no especificó una.
 *
 * Uso:
 *   Cita cita = new CitaUrgenciaBuilder()
 *       .conPacienteId(3L)
 *       .conMotivo("Dolor agudo en zona lumbar")
 *       .conEstadoInicial()
 *       .aplicarReglasNegocio()
 *       .build();
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class CitaUrgenciaBuilder extends CitaBuilder {

    public CitaUrgenciaBuilder() {
        this.tipoCita = "URGENCIA";
    }

    /**
     * Las urgencias comienzan CONFIRMADAS de inmediato.
     */
    @Override
    public CitaUrgenciaBuilder conEstadoInicial() {
        this.estado = "CONFIRMADA";
        return this;
    }

    /**
     * Reglas de urgencia:
     *  - Si no hay fechaHora, se usa el momento actual (la urgencia es ahora).
     *  - Si no hay motivo, se pone el texto de urgencia genérica.
     *  - El motivo lleva el prefijo [ALTA PRIORIDAD] para destacar en listados.
     */
    @Override
    public CitaUrgenciaBuilder aplicarReglasNegocio() {
        if (this.fechaHora == null || this.fechaHora.isBlank()) {
            // Fecha y hora actuales en formato ISO-8601 local
            this.fechaHora = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        if (this.motivo == null || this.motivo.isBlank()) {
            this.motivo = "Atención de urgencia";
        }
        // Anteponer indicador de alta prioridad
        if (!this.motivo.startsWith("[ALTA PRIORIDAD]")) {
            this.motivo = "[ALTA PRIORIDAD] " + this.motivo;
        }
        return this;
    }
}
