package com.piedraazul.citas.builder;

import com.piedraazul.citas.client.PacienteClient;
import com.piedraazul.citas.repository.CitaRepository;
import com.piedraazul.citas.service.CitaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * Pruebas unitarias para CitaService.resolverBuilder().
 *
 * Verifican que la lógica de selección de Builder en el servicio
 * devuelve el tipo correcto según el tipoCita del request.
 * Se usa mock para las dependencias externas (sin levantar contexto Spring).
 */
@DisplayName("CitaService — resolverBuilder()")
class CitaServiceResolverBuilderTest {

    private CitaService citaService;

    @BeforeEach
    void setUp() {
        // Mocks mínimos: no necesitamos comportamiento real para estas pruebas
        CitaRepository repoMock    = mock(CitaRepository.class);
        PacienteClient clientMock  = mock(PacienteClient.class);
        citaService = new CitaService(repoMock, clientMock);
    }

    @Test
    @DisplayName("'CONSULTA' debe devolver CitaConsultaBuilder")
    void resolverConsulta() {
        CitaBuilder builder = citaService.resolverBuilder("CONSULTA");
        assertInstanceOf(CitaConsultaBuilder.class, builder);
    }

    @Test
    @DisplayName("'consulta' en minúsculas también debe devolver CitaConsultaBuilder")
    void resolverConsultaMinusculas() {
        CitaBuilder builder = citaService.resolverBuilder("consulta");
        assertInstanceOf(CitaConsultaBuilder.class, builder);
    }

    @Test
    @DisplayName("'TERAPIA' debe devolver CitaTerapiaBuilder")
    void resolverTerapia() {
        CitaBuilder builder = citaService.resolverBuilder("TERAPIA");
        assertInstanceOf(CitaTerapiaBuilder.class, builder);
    }

    @Test
    @DisplayName("'URGENCIA' debe devolver CitaUrgenciaBuilder")
    void resolverUrgencia() {
        CitaBuilder builder = citaService.resolverBuilder("URGENCIA");
        assertInstanceOf(CitaUrgenciaBuilder.class, builder);
    }

    @Test
    @DisplayName("Tipo desconocido debe devolver CitaConsultaBuilder por defecto")
    void resolverTipoDesconocido() {
        CitaBuilder builder = citaService.resolverBuilder("OTRO_TIPO");
        assertInstanceOf(CitaConsultaBuilder.class, builder,
                "El tipo desconocido debe caer en el caso por defecto (CONSULTA)");
    }

    @Test
    @DisplayName("Tipo nulo debe devolver CitaConsultaBuilder por defecto")
    void resolverTipoNulo() {
        CitaBuilder builder = citaService.resolverBuilder(null);
        assertInstanceOf(CitaConsultaBuilder.class, builder,
                "Un tipoCita nulo debe devolver el builder por defecto");
    }
}
