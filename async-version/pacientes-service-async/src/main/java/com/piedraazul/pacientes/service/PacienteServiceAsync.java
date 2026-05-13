package com.piedraazul.pacientes.service;

import com.piedraazul.pacientes.dto.PacienteDTO;
import com.piedraazul.pacientes.entity.Paciente;
import com.piedraazul.pacientes.messaging.PacienteEventoDTO;
import com.piedraazul.pacientes.messaging.PacientePublisher;
import com.piedraazul.pacientes.repository.PacienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class PacienteServiceAsync {

    private final PacienteRepository repository;
    private final PacientePublisher publisher;

    public PacienteServiceAsync(PacienteRepository repository, PacientePublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public List<PacienteDTO> listarTodos() {
        return repository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public PacienteDTO buscarPorId(Long id) {
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado: " + id)));
    }

    /**
     * Registra un paciente y publica un evento asíncrono.
     *
     * FLUJO:
     *  1. Guardar paciente en BD
     *  2. Publicar evento PACIENTE_REGISTRADO en RabbitMQ
     *     → citas-service lo recibe y actualiza su caché
     *  3. Devolver respuesta al cliente
     */
    public PacienteDTO registrar(PacienteDTO dto) {
        if (repository.existsByDni(dto.getDni())) {
            throw new IllegalArgumentException("Ya existe paciente con DNI: " + dto.getDni());
        }
        Paciente saved = repository.save(toEntity(dto));

        // Publicar evento asíncrono (no bloquea)
        PacienteEventoDTO evento = new PacienteEventoDTO();
        evento.setPacienteId(saved.getId());
        evento.setNombres(saved.getNombres());
        evento.setApellidos(saved.getApellidos());
        evento.setDni(saved.getDni());
        evento.setCorreo(saved.getCorreo());
        evento.setTelefono(saved.getTelefono());
        publisher.publicarPacienteRegistrado(evento);

        return toDTO(saved);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Paciente no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    // ── Mappers ───────────────────────────────────────────────────────────────

    public PacienteDTO toDTO(Paciente p) {
        return new PacienteDTO(p.getId(), p.getNombres(), p.getApellidos(),
                p.getDni(), p.getTelefono(), p.getGenero(),
                p.getFechaNacimiento(), p.getCorreo());
    }

    private Paciente toEntity(PacienteDTO dto) {
        return new Paciente(dto.getNombres(), dto.getApellidos(), dto.getDni(),
                dto.getTelefono(), dto.getGenero(), dto.getFechaNacimiento(), dto.getCorreo());
    }
}
