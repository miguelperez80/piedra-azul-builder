package com.piedraazul.pacientes.service;

import com.piedraazul.pacientes.dto.PacienteDTO;
import com.piedraazul.pacientes.entity.Paciente;
import com.piedraazul.pacientes.repository.PacienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class PacienteService {

    private final PacienteRepository repository;

    public PacienteService(PacienteRepository repository) {
        this.repository = repository;
    }

    public List<PacienteDTO> listarTodos() {
        return repository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public PacienteDTO buscarPorId(Long id) {
        Paciente p = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado con id: " + id));
        return toDTO(p);
    }

    public PacienteDTO buscarPorDni(String dni) {
        Paciente p = repository.findByDni(dni)
                .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado con DNI: " + dni));
        return toDTO(p);
    }

    public PacienteDTO registrar(PacienteDTO dto) {
        if (repository.existsByDni(dto.getDni())) {
            throw new IllegalArgumentException("Ya existe un paciente con el DNI: " + dto.getDni());
        }
        Paciente paciente = toEntity(dto);
        return toDTO(repository.save(paciente));
    }

    public PacienteDTO actualizar(Long id, PacienteDTO dto) {
        Paciente existing = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Paciente no encontrado con id: " + id));
        existing.setNombres(dto.getNombres());
        existing.setApellidos(dto.getApellidos());
        existing.setTelefono(dto.getTelefono());
        existing.setGenero(dto.getGenero());
        existing.setFechaNacimiento(dto.getFechaNacimiento());
        existing.setCorreo(dto.getCorreo());
        return toDTO(repository.save(existing));
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Paciente no encontrado con id: " + id);
        }
        repository.deleteById(id);
    }

    // ── Mappers ──────────────────────────────────────────────────────────────

    public PacienteDTO toDTO(Paciente p) {
        return new PacienteDTO(
                p.getId(), p.getNombres(), p.getApellidos(), p.getDni(),
                p.getTelefono(), p.getGenero(), p.getFechaNacimiento(), p.getCorreo()
        );
    }

    private Paciente toEntity(PacienteDTO dto) {
        return new Paciente(
                dto.getNombres(), dto.getApellidos(), dto.getDni(),
                dto.getTelefono(), dto.getGenero(), dto.getFechaNacimiento(), dto.getCorreo()
        );
    }
}
