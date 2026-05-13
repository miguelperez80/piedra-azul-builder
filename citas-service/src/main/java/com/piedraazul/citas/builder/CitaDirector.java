package com.piedraazul.citas.builder;

import com.piedraazul.citas.entity.Cita;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 * PATRÓN BUILDER — Director
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * El Director conoce el ORDEN CORRECTO de los pasos de construcción y los
 * orquesta, pero no conoce el tipo concreto de builder que recibe.
 * El cliente (CitaService) elige qué builder pasarle según el tipo de cita.
 *
 * Separación de responsabilidades:
 *  - CitaBuilder (y subclases): CÓMO se construye cada tipo de cita.
 *  - CitaDirector:              EN QUÉ ORDEN se llaman los pasos.
 *  - CitaService:               CUÁNDO se construye y dónde se persiste.
 *
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class CitaDirector {

    private CitaBuilder builder;

    public CitaDirector(CitaBuilder builder) {
        this.builder = builder;
    }

    /** Permite reutilizar el director con un builder diferente. */
    public void setBuilder(CitaBuilder builder) {
        this.builder = builder;
    }

    /**
     * Construye una cita completa siguiendo el orden estándar:
     *  1. Datos del paciente y horario (responsabilidad del llamador previo)
     *  2. Estado inicial según el tipo de cita
     *  3. Reglas de negocio específicas del tipo
     *  4. Objeto Cita validado y listo para persistir
     *
     * @param pacienteId ID del paciente
     * @param fechaHora  Fecha y hora ISO-8601
     * @param motivo     Motivo de la cita (puede ser null para urgencias)
     * @param profesional Nombre del profesional asignado (puede ser null)
     * @return entidad Cita construida
     */
    public Cita construir(Long pacienteId, String fechaHora, String motivo, String profesional) {
        return builder
                .conPacienteId(pacienteId)
                .conFechaHora(fechaHora)
                .conMotivo(motivo)
                .conProfesional(profesional)
                .conEstadoInicial()        // paso polimórfico — cada builder decide el estado
                .aplicarReglasNegocio()    // paso polimórfico — cada builder aplica sus reglas
                .build();                  // validación y creación del objeto
    }

    /**
     * Sobrecarga mínima para urgencias (sin profesional ni motivo requeridos).
     */
    public Cita construirUrgencia(Long pacienteId, String motivo) {
        return builder
                .conPacienteId(pacienteId)
                .conMotivo(motivo)
                .conEstadoInicial()
                .aplicarReglasNegocio()   // aplica fechaHora = now() si es urgencia
                .build();
    }
}
