package com.piedraazul.citas.service;

import com.piedraazul.citas.dto.CitaRequestDTO;
import com.piedraazul.citas.dto.CitaResponseDTO;
import com.piedraazul.citas.dto.PacienteDTO;
import com.piedraazul.citas.entity.Cita;
import com.piedraazul.citas.entity.PacienteCacheEntry;
import com.piedraazul.citas.messaging.CitaEventoDTO;
import com.piedraazul.citas.messaging.CitaPublisher;
import com.piedraazul.citas.repository.CitaRepository;
import com.piedraazul.citas.repository.PacienteCacheRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class CitaServiceAsync {

    private final CitaRepository citaRepository;
    private final PacienteCacheRepository cacheRepo;
    private final CitaPublisher publisher;

    public CitaServiceAsync(CitaRepository citaRepository,
                            PacienteCacheRepository cacheRepo,
                            CitaPublisher publisher) {
        this.citaRepository = citaRepository;
        this.cacheRepo = cacheRepo;
        this.publisher = publisher;
    }

    public List<CitaResponseDTO> listarTodas() {
        return citaRepository.findAll()
                .stream()
                .map(this::enriquecer)
                .collect(Collectors.toList());
    }

    public CitaResponseDTO buscarPorId(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cita no encontrada: " + id));
        return enriquecer(cita);
    }

    /**
     * FLUJO ASÍNCRONO:
     *
     *  1. Verificar que el paciente esté en la caché local
     *     (sus datos llegaron por evento al registrarse)
     *  2. Guardar la cita en BD local
     *  3. Publicar evento "CITA_AGENDADA" en RabbitMQ (no bloquea)
     *  4. Responder inmediatamente al cliente
     *
     * En paralelo, RabbitMQ entrega el evento a pacientes-service
     * que puede enviar un correo de confirmación, actualizar estadísticas, etc.
     */
    public CitaResponseDTO agendarCita(CitaRequestDTO request) {
        // Paso 1: leer datos del paciente desde caché local (sin llamada HTTP)
        PacienteCacheEntry cache = cacheRepo.findByPacienteId(request.getPacienteId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Paciente id=" + request.getPacienteId() +
                        " no encontrado en caché. ¿Ya fue registrado?"));

        // Paso 2: persistir
        Cita cita = new Cita(
                request.getPacienteId(),
                request.getFechaHora(),
                request.getMotivo(),
                "PENDIENTE"
        );
        cita = citaRepository.save(cita);

        // Paso 3: publicar evento asíncrono (fire-and-forget)
        CitaEventoDTO evento = new CitaEventoDTO(
                cita.getId(),
                cache.getPacienteId(),
                cache.getNombres() + " " + cache.getApellidos(),
                cache.getCorreo(),
                cita.getFechaHora(),
                cita.getMotivo(),
                cita.getEstado(),
                "CITA_AGENDADA"
        );
        publisher.publicarCitaAgendada(evento);

        // Paso 4: respuesta inmediata
        return buildResponse(cita, cache);
    }

    public void cancelar(Long id) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cita no encontrada: " + id));
        cita.setEstado("CANCELADA");
        citaRepository.save(cita);

        // Publicar evento de cancelación
        cacheRepo.findByPacienteId(cita.getPacienteId()).ifPresent(cache -> {
            CitaEventoDTO evento = new CitaEventoDTO(
                    cita.getId(), cache.getPacienteId(),
                    cache.getNombres() + " " + cache.getApellidos(),
                    cache.getCorreo(), cita.getFechaHora(),
                    cita.getMotivo(), "CANCELADA", "CITA_CANCELADA"
            );
            publisher.publicarCitaCancelada(evento);
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private CitaResponseDTO enriquecer(Cita cita) {
        PacienteCacheEntry cache = cacheRepo
                .findByPacienteId(cita.getPacienteId())
                .orElse(null);
        return buildResponse(cita, cache);
    }

    private CitaResponseDTO buildResponse(Cita cita, PacienteCacheEntry cache) {
        CitaResponseDTO dto = new CitaResponseDTO();
        dto.setId(cita.getId());
        dto.setFechaHora(cita.getFechaHora());
        dto.setMotivo(cita.getMotivo());
        dto.setEstado(cita.getEstado());

        if (cache != null) {
            PacienteDTO p = new PacienteDTO();
            p.setId(cache.getPacienteId());
            p.setNombres(cache.getNombres());
            p.setApellidos(cache.getApellidos());
            p.setDni(cache.getDni());
            p.setCorreo(cache.getCorreo());
            p.setTelefono(cache.getTelefono());
            dto.setPaciente(p);
        }
        return dto;
    }
}
