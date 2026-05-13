package com.piedraazul.citas.service;

import com.piedraazul.citas.builder.*;
import com.piedraazul.citas.client.PacienteClient;
import com.piedraazul.citas.dto.CitaRequestDTO;
import com.piedraazul.citas.dto.CitaResponseDTO;
import com.piedraazul.citas.dto.PacienteDTO;
import com.piedraazul.citas.entity.Cita;
import com.piedraazul.citas.repository.CitaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final PacienteClient pacienteClient;

    public CitaService(CitaRepository citaRepository, PacienteClient pacienteClient) {
        this.citaRepository = citaRepository;
        this.pacienteClient = pacienteClient;
    }

    /**
     * Lista todas las citas enriqueciendo cada una con datos del paciente.
     * Cada item hace una llamada síncrona a pacientes-service.
     */
    public List<CitaResponseDTO> listarTodas() {
        return citaRepository.findAll()
                .stream()
                .map(this::enriquecer)
                .collect(Collectors.toList());
    }

    public CitaResponseDTO buscarPorId(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cita no encontrada con id: " + id));
        return enriquecer(cita);
    }

    public List<CitaResponseDTO> buscarPorPaciente(Long pacienteId) {
        // Verificar que el paciente exista (llamada síncrona)
        pacienteClient.obtenerPaciente(pacienteId);
        return citaRepository.findByPacienteId(pacienteId)
                .stream()
                .map(this::enriquecer)
                .collect(Collectors.toList());
    }

    /**
     * Crea una nueva cita usando el patrón BUILDER.
     *
     * FLUJO:
     *  1. Validar que el paciente existe (comunicación síncrona REST).
     *  2. Seleccionar el Builder concreto según tipoCita del request.
     *  3. El Director orquesta los pasos del Builder.
     *  4. Persistir la entidad Cita producida por el Builder.
     *  5. Retornar la cita enriquecida con datos del paciente.
     *
     * ANTES (sin Builder):
     *   new Cita(pacienteId, fechaHora, motivo, "PENDIENTE")
     *   — todo hardcodeado, sin reglas de negocio por tipo.
     *
     * AHORA (con Builder):
     *   Cada tipo de cita (Consulta/Terapia/Urgencia) tiene su propio
     *   Builder con su estado inicial y sus reglas encapsuladas.
     */
    public CitaResponseDTO agendarCita(CitaRequestDTO request) {
        // Paso 1: validar paciente (comunicación síncrona — sin cambios)
        PacienteDTO paciente = pacienteClient.obtenerPaciente(request.getPacienteId());

        // Paso 2: seleccionar el Builder concreto según el tipo de cita
        CitaBuilder builderConcreto = resolverBuilder(request.getTipoCita());

        // Paso 3: el Director orquesta la construcción
        CitaDirector director = new CitaDirector(builderConcreto);
        Cita cita = director.construir(
                request.getPacienteId(),
                request.getFechaHora(),
                request.getMotivo(),
                request.getProfesional()
        );

        // Paso 4: persistir
        cita = citaRepository.save(cita);

        // Paso 5: construir respuesta
        CitaResponseDTO response = new CitaResponseDTO();
        response.setId(cita.getId());
        response.setPaciente(paciente);
        response.setFechaHora(cita.getFechaHora());
        response.setMotivo(cita.getMotivo());
        response.setEstado(cita.getEstado());
        return response;
    }

    public CitaResponseDTO cambiarEstado(Long id, String nuevoEstado) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cita no encontrada con id: " + id));
        cita.setEstado(nuevoEstado.toUpperCase());
        citaRepository.save(cita);
        return enriquecer(cita);
    }

    public void cancelar(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cita no encontrada con id: " + id));
        cita.setEstado("CANCELADA");
        citaRepository.save(cita);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Fábrica simple que devuelve el Builder concreto según el tipo.
     * Aplica el principio de separación de responsabilidades: CitaService
     * delega la construcción al Builder, no la hace él mismo.
     */
    CitaBuilder resolverBuilder(String tipoCita) {
        if (tipoCita == null) return new CitaConsultaBuilder();
        return switch (tipoCita.toUpperCase()) {
            case "TERAPIA"  -> new CitaTerapiaBuilder();
            case "URGENCIA" -> new CitaUrgenciaBuilder();
            default         -> new CitaConsultaBuilder();
        };
    }

    private CitaResponseDTO enriquecer(Cita cita) {
        CitaResponseDTO dto = new CitaResponseDTO();
        dto.setId(cita.getId());
        dto.setFechaHora(cita.getFechaHora());
        dto.setMotivo(cita.getMotivo());
        dto.setEstado(cita.getEstado());
        // Llamada síncrona para obtener datos del paciente
        try {
            dto.setPaciente(pacienteClient.obtenerPaciente(cita.getPacienteId()));
        } catch (Exception e) {
            // Si el servicio no está disponible, se incluye un DTO mínimo
            PacienteDTO fallback = new PacienteDTO();
            fallback.setId(cita.getPacienteId());
            fallback.setNombres("[pacientes-service no disponible]");
            dto.setPaciente(fallback);
        }
        return dto;
    }
}
