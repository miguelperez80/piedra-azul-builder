package com.piedraazul.citas.builder;

import com.piedraazul.citas.entity.Cita;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CitaUrgenciaBuilder.
 *
 * Verifican:
 *  - Estado inicial CONFIRMADA
 *  - FechaHora automática (LocalDateTime.now()) cuando no se proporciona
 *  - Prefijo [ALTA PRIORIDAD] en el motivo
 *  - No duplicar el prefijo si ya existe
 *  - Motivo por defecto cuando es nulo
 */
@DisplayName("CitaUrgenciaBuilder — Pruebas Unitarias")
class CitaUrgenciaBuilderTest {

    @Test
    @DisplayName("Debe construir urgencia con estado CONFIRMADA")
    void urgenciaDebeEstarConfirmada() {
        Cita cita = new CitaUrgenciaBuilder()
                .conPacienteId(20L)
                .conFechaHora("2026-07-01T18:00:00")
                .conMotivo("Dolor agudo")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertEquals("CONFIRMADA", cita.getEstado());
    }

    @Test
    @DisplayName("Debe agregar prefijo [ALTA PRIORIDAD] al motivo")
    void debeAgregarPrefijoDePrioridad() {
        Cita cita = new CitaUrgenciaBuilder()
                .conPacienteId(21L)
                .conFechaHora("2026-07-02T08:30:00")
                .conMotivo("Dolor en el pecho")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertTrue(cita.getMotivo().contains("[ALTA PRIORIDAD]"),
                "El motivo de urgencia debe incluir el prefijo de alta prioridad");
        assertTrue(cita.getMotivo().contains("Dolor en el pecho"));
    }

    @Test
    @DisplayName("No debe duplicar el prefijo [ALTA PRIORIDAD] si ya existe")
    void noDuplicarPrefijoSiYaExiste() {
        Cita cita = new CitaUrgenciaBuilder()
                .conPacienteId(22L)
                .conFechaHora("2026-07-03T09:00:00")
                .conMotivo("[ALTA PRIORIDAD] Fractura")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        // Contar ocurrencias del prefijo
        int count = cita.getMotivo().split("\\[ALTA PRIORIDAD\\]", -1).length - 1;
        assertEquals(1, count, "El prefijo [ALTA PRIORIDAD] no debe aparecer duplicado");
    }

    @Test
    @DisplayName("Debe asignar motivo por defecto cuando es nulo")
    void motivoPorDefectoEnUrgencia() {
        Cita cita = new CitaUrgenciaBuilder()
                .conPacienteId(23L)
                .conFechaHora("2026-07-04T10:00:00")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertTrue(cita.getMotivo().contains("Atención de urgencia"));
    }

    @Test
    @DisplayName("Debe usar fecha y hora actual si no se proporciona fechaHora")
    void debUsarFechaActualSiNoSeProvee() {
        Cita cita = new CitaUrgenciaBuilder()
                .conPacienteId(24L)
                .conMotivo("Mareo repentino")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertNotNull(cita.getFechaHora(),
                "FechaHora debe asignarse automáticamente en urgencias");
        assertFalse(cita.getFechaHora().isBlank(),
                "FechaHora automática no debe estar vacía");
    }

    @Test
    @DisplayName("Tipo URGENCIA debe aparecer en el motivo")
    void tipoUrgenciaEnMotivo() {
        Cita cita = new CitaUrgenciaBuilder()
                .conPacienteId(25L)
                .conFechaHora("2026-07-05T07:00:00")
                .conMotivo("Convulsión")
                .conEstadoInicial()
                .aplicarReglasNegocio()
                .build();

        assertTrue(cita.getMotivo().contains("URGENCIA"));
    }
}
