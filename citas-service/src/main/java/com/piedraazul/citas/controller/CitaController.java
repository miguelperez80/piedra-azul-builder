package com.piedraazul.citas.controller;

import com.piedraazul.citas.dto.CitaRequestDTO;
import com.piedraazul.citas.dto.CitaResponseDTO;
import com.piedraazul.citas.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Expone la API REST del microservicio de Citas.
 *
 * Endpoints:
 *   GET    /api/citas                        → listar todas las citas
 *   GET    /api/citas/{id}                   → buscar por id
 *   GET    /api/citas/paciente/{pacienteId}  → citas de un paciente
 *   POST   /api/citas                        → agendar cita
 *   PATCH  /api/citas/{id}/estado            → cambiar estado
 *   DELETE /api/citas/{id}                   → cancelar cita
 */
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService service;

    public CitaController(CitaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<CitaResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.buscarPorId(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<?> buscarPorPaciente(@PathVariable Long pacienteId) {
        try {
            return ResponseEntity.ok(service.buscarPorPaciente(pacienteId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> agendar(@Valid @RequestBody CitaRequestDTO request) {
        try {
            CitaResponseDTO cita = service.agendarCita(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(cita);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id,
                                           @RequestParam String estado) {
        try {
            return ResponseEntity.ok(service.cambiarEstado(id, estado));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable Long id) {
        try {
            service.cancelar(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
