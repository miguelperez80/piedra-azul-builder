package com.piedraazul.citas.builder;

import com.piedraazul.citas.entity.Cita;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CitaConsultaBuilder.
 *
 * Verifican:
 *  - Estado inicial correcto (PENDIENTE)
 *  - Motivo por defecto cuando no se proporciona
 *  - Tipo de cita incluido en el motivo final
 *  - Validación de campos obligatorios
 *  - API fluida (method chaining) funciona correctamente
 */
@DisplayName("CitaConsultaBuilder — Pruebas Unitarias")
class CitaConsultaBuilderTest {

    @Test
    @DisplayName("Debe construir una cita de consulta con todos los campos")
    void construirConsultaCompleta() {
        Cita cita = new CitaConsultaBuilder()
                .conPacienteId(1L)
                .conFechaHora("2026-07-10T09:00:00")
                .conMotivo("Control mensual")
                .conProfesional("Dr. García")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertNotNull(cita);
        assertEquals(1L, cita.getPacienteId());
        assertEquals("2026-07-10T09:00:00", cita.getFechaHora());
        assertEquals("PENDIENTE", cita.getEstado());
        assertTrue(cita.getMotivo().contains("CONSULTA"),
                "El motivo debe contener el tipo de cita");
        assertTrue(cita.getMotivo().contains("Control mensual"));
        assertTrue(cita.getMotivo().contains("Dr. García"));
    }

    @Test
    @DisplayName("Debe asignar estado PENDIENTE como estado inicial")
    void estadoInicialDebeSerPendiente() {
        Cita cita = new CitaConsultaBuilder()
                .conPacienteId(2L)
                .conFechaHora("2026-08-01T10:00:00")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertEquals("PENDIENTE", cita.getEstado());
    }

    @Test
    @DisplayName("Debe asignar motivo por defecto cuando el motivo es nulo")
    void motivoPorDefectoCuandoNulo() {
        Cita cita = new CitaConsultaBuilder()
                .conPacienteId(3L)
                .conFechaHora("2026-08-15T14:00:00")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertNotNull(cita.getMotivo());
        assertTrue(cita.getMotivo().contains("Consulta general"),
                "Debe incluir el motivo por defecto 'Consulta general'");
    }

    @Test
    @DisplayName("Debe asignar motivo por defecto cuando el motivo está vacío")
    void motivoPorDefectoCuandoVacio() {
        Cita cita = new CitaConsultaBuilder()
                .conPacienteId(4L)
                .conFechaHora("2026-09-01T08:00:00")
                .conMotivo("   ")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertTrue(cita.getMotivo().contains("Consulta general"));
    }

    @Test
    @DisplayName("Debe lanzar excepción si falta el pacienteId")
    void lanzarExcepcionSinPacienteId() {
        CitaConsultaBuilder builder = new CitaConsultaBuilder()
                .conFechaHora("2026-07-10T09:00:00")
                .conEstadoInicial()
                .aplicarReglasNegocio();

        IllegalStateException ex = assertThrows(IllegalStateException.class, builder::build);
        assertTrue(ex.getMessage().contains("pacienteId"));
    }

    @Test
    @DisplayName("Debe lanzar excepción si falta la fechaHora")
    void lanzarExcepcionSinFechaHora() {
        CitaConsultaBuilder builder = new CitaConsultaBuilder()
                .conPacienteId(5L)
                .conEstadoInicial()
                .aplicarReglasNegocio();

        IllegalStateException ex = assertThrows(IllegalStateException.class, builder::build);
        assertTrue(ex.getMessage().contains("fechaHora"));
    }

    @Test
    @DisplayName("Debe lanzar excepción si conEstadoInicial no fue llamado")
    void lanzarExcepcionSinEstado() {
        CitaConsultaBuilder builder = new CitaConsultaBuilder()
                .conPacienteId(6L)
                .conFechaHora("2026-07-10T09:00:00")
                .aplicarReglasNegocio();

        IllegalStateException ex = assertThrows(IllegalStateException.class, builder::build);
        assertTrue(ex.getMessage().contains("estado"));
    }
}
