package com.piedraazul.citas.builder;

import com.piedraazul.citas.entity.Cita;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CitaTerapiaBuilder.
 *
 * Verifican:
 *  - Estado inicial correcto (CONFIRMADA)
 *  - Obligatoriedad del campo profesional
 *  - Motivo por defecto
 *  - Tipo "TERAPIA" incluido en el motivo
 */
@DisplayName("CitaTerapiaBuilder — Pruebas Unitarias")
class CitaTerapiaBuilderTest {

    @Test
    @DisplayName("Debe construir cita de terapia con todos los campos válidos")
    void construirTerapiaCompleta() {
        Cita cita = new CitaTerapiaBuilder()
                .conPacienteId(10L)
                .conFechaHora("2026-07-20T15:00:00")
                .conMotivo("Acupuntura — sesión inicial")
                .conProfesional("Terapeuta Ruiz")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertNotNull(cita);
        assertEquals(10L, cita.getPacienteId());
        assertEquals("CONFIRMADA", cita.getEstado(),
                "Las terapias deben confirmarse automáticamente");
        assertTrue(cita.getMotivo().contains("TERAPIA"));
        assertTrue(cita.getMotivo().contains("Acupuntura"));
        assertTrue(cita.getMotivo().contains("Terapeuta Ruiz"));
    }

    @Test
    @DisplayName("Debe establecer estado CONFIRMADA como estado inicial")
    void estadoInicialDebeSerConfirmada() {
        Cita cita = new CitaTerapiaBuilder()
                .conPacienteId(11L)
                .conFechaHora("2026-07-21T10:00:00")
                .conProfesional("Terapeuta López")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertEquals("CONFIRMADA", cita.getEstado());
    }

    @Test
    @DisplayName("Debe asignar motivo por defecto si no se proporciona")
    void motivoPorDefectoEnTerapia() {
        Cita cita = new CitaTerapiaBuilder()
                .conPacienteId(12L)
                .conFechaHora("2026-07-22T11:00:00")
                .conProfesional("Terapeuta Mora")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertTrue(cita.getMotivo().contains("Sesión de terapia alternativa"));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando no se asigna profesional")
    void lanzarExcepcionSinProfesional() {
        CitaTerapiaBuilder builder = new CitaTerapiaBuilder()
                .conPacienteId(13L)
                .conFechaHora("2026-07-23T09:00:00")
                .conMotivo("Reiki")
                .conEstadoInicial();

        // La excepción se lanza en aplicarReglasNegocio() porque el profesional es obligatorio
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                builder::aplicarReglasNegocio);
        assertTrue(ex.getMessage().contains("profesional"));
        assertTrue(ex.getMessage().contains("TERAPIA"));
    }

    @Test
    @DisplayName("Debe lanzar excepción si falta el pacienteId en terapia")
    void lanzarExcepcionSinPacienteIdEnTerapia() {
        CitaTerapiaBuilder builder = new CitaTerapiaBuilder()
                .conFechaHora("2026-07-24T10:00:00")
                .conProfesional("Terapeuta X")
                .conEstadoInicial()
                .aplicarReglasNegocio();

        assertThrows(IllegalStateException.class, builder::build);
    }
}
