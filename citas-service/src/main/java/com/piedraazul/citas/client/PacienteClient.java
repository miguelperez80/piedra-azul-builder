package com.piedraazul.citas.client;

import com.piedraazul.citas.dto.PacienteDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.NoSuchElementException;

/**
 * ============================================================
 *   COMUNICACIÓN SÍNCRONA — RestTemplate (HTTP/REST)
 * ============================================================
 *
 * Este cliente hace una llamada HTTP directa y BLOQUEA el hilo
 * hasta recibir la respuesta de pacientes-service.
 *
 * Ventajas:  simple, respuesta inmediata, fácil de depurar.
 * Desventajas: acoplamiento temporal; si pacientes-service cae,
 *              citas-service también falla.
 */
@Component
public class PacienteClient {

    private final RestTemplate restTemplate;
    private final String pacientesBaseUrl;

    public PacienteClient(RestTemplate restTemplate,
                          @Value("${pacientes.service.url}") String pacientesBaseUrl) {
        this.restTemplate = restTemplate;
        this.pacientesBaseUrl = pacientesBaseUrl;
    }

    /**
     * Consulta síncronamente el microservicio de pacientes.
     *
     * @param pacienteId ID del paciente
     * @return DTO con los datos del paciente
     * @throws NoSuchElementException si el paciente no existe (404)
     * @throws RuntimeException       si pacientes-service no está disponible
     */
    public PacienteDTO obtenerPaciente(Long pacienteId) {
        String url = pacientesBaseUrl + "/api/pacientes/" + pacienteId;
        try {
            // LLAMADA SÍNCRONA: espera la respuesta antes de continuar
            return restTemplate.getForObject(url, PacienteDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException("Paciente no encontrado con id: " + pacienteId);
        } catch (ResourceAccessException e) {
            throw new RuntimeException(
                "No se puede conectar con pacientes-service en: " + pacientesBaseUrl +
                ". Verifique que el servicio esté activo.", e);
        }
    }
}
