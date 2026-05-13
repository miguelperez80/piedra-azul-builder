package com.piedraazul.citas.repository;

import com.piedraazul.citas.entity.PacienteCacheEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PacienteCacheRepository extends JpaRepository<PacienteCacheEntry, Long> {
    Optional<PacienteCacheEntry> findByPacienteId(Long pacienteId);
}
