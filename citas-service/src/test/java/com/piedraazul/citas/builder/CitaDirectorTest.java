package com.piedraazul.citas.builder;

import com.piedraazul.citas.entity.Cita;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CitaDirector.
 *
 * El Director orquesta el orden de los pasos de construcción.
 * Estas pruebas verifican que el Director produce resultados
 * correctos independientemente del Builder concreto que recibe.
 */
@DisplayName("CitaDirector — Pruebas Unitarias")
class CitaDirectorTest {

    @Test
    @DisplayName("Director con ConsultaBuilder debe producir cita PENDIENTE")
    void directorConConsulta() {
        CitaDirector director = new CitaDirector(new CitaConsultaBuilder());

        Cita cita = director.construir(
                1L,
                "2026-08-01T09:00:00",
                "Revisión general",
                "Dr. Pérez"
        );

        assertNotNull(cita);
        assertEquals(1L, cita.getPacienteId());
        assertEquals("PENDIENTE", cita.getEstado());
        assertTrue(cita.getMotivo().contains("CONSULTA"));
        assertTrue(cita.getMotivo().contains("Revisión general"));
    }

    @Test
    @DisplayName("Director con TerapiaBuilder debe producir cita CONFIRMADA")
    void directorConTerapia() {
        CitaDirector director = new CitaDirector(new CitaTerapiaBuilder());

        Cita cita = director.construir(
                2L,
                "2026-08-10T14:00:00",
                "Reflexología",
                "Terapeuta Sánchez"
        );

        assertEquals("CONFIRMADA", cita.getEstado());
        assertTrue(cita.getMotivo().contains("TERAPIA"));
        assertTrue(cita.getMotivo().contains("Reflexología"));
    }

    @Test
    @DisplayName("Director con UrgenciaBuilder debe producir cita CONFIRMADA con alta prioridad")
    void directorConUrgencia() {
        CitaDirector director = new CitaDirector(new CitaUrgenciaBuilder());

        Cita cita = director.construir(
                3L,
                "2026-08-15T22:00:00",
                "Caída y posible fractura",
                null
        );

        assertEquals("CONFIRMADA", cita.getEstado());
        assertTrue(cita.getMotivo().contains("[ALTA PRIORIDAD]"));
        assertTrue(cita.getMotivo().contains("URGENCIA"));
    }

    @Test
    @DisplayName("Director puede cambiar de builder mediante setBuilder()")
    void directorCambiaBuilder() {
        CitaDirector director = new CitaDirector(new CitaConsultaBuilder());

        // Primera cita: consulta
        Cita consulta = director.construir(4L, "2026-08-20T09:00:00", "Chequeo", "Dr. A");
        assertEquals("PENDIENTE", consulta.getEstado());

        // Cambiar a urgencia
        director.setBuilder(new CitaUrgenciaBuilder());
        Cita urgencia = director.construir(5L, "2026-08-20T10:00:00", "Desmayo", null);
        assertEquals("CONFIRMADA", urgencia.getEstado());
        assertTrue(urgencia.getMotivo().contains("[ALTA PRIORIDAD]"));
    }

    @Test
    @DisplayName("construirUrgencia() debe funcionar sin fechaHora explícita")
    void construirUrgenciaSinFechaHora() {
        CitaDirector director = new CitaDirector(new CitaUrgenciaBuilder());

        Cita cita = director.construirUrgencia(6L, "Pérdida de conciencia");

        assertNotNull(cita);
        assertEquals("CONFIRMADA", cita.getEstado());
        assertNotNull(cita.getFechaHora());
        assertFalse(cita.getFechaHora().isBlank());
    }

    @Test
    @DisplayName("Director lanza excepción si TerapiaBuilder no tiene profesional")
    void directorFallaEnTerapiaSinProfesional() {
        CitaDirector director = new CitaDirector(new CitaTerapiaBuilder());

        assertThrows(IllegalStateException.class, () ->
                director.construir(7L, "2026-09-01T10:00:00", "Masaje terapéutico", null)
        );
    }
}
