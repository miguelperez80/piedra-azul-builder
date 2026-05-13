package com.piedraazul.citas.messaging;

import com.piedraazul.citas.entity.PacienteCacheEntry;
import com.piedraazul.citas.repository.PacienteCacheRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * ============================================================
 *   CONSUMER ASÍNCRONO — citas-service escucha pacientes
 * ============================================================
 *
 * Cuando pacientes-service registra un paciente, publica un evento.
 * Este listener lo recibe y guarda los datos en una caché local.
 *
 * Esto elimina la necesidad de llamadas síncronas al momento
 * de consultar los datos del paciente en una cita.
 *
 * Patrón: "Event-Driven Data Synchronization"
 */
@Component
public class PacienteListener {

    private static final Logger log = LoggerFactory.getLogger(PacienteListener.class);

    private final PacienteCacheRepository cacheRepo;

    public PacienteListener(PacienteCacheRepository cacheRepo) {
        this.cacheRepo = cacheRepo;
    }

    @RabbitListener(queues = "${rabbitmq.queue.paciente-registrado}")
    public void onPacienteRegistrado(PacienteEventoDTO evento) {
        log.info("[ASYNC] Evento recibido → {} | pacienteId={}",
                evento.getTipoEvento(), evento.getPacienteId());

        // Actualizar caché local de pacientes
        PacienteCacheEntry entry = cacheRepo
                .findByPacienteId(evento.getPacienteId())
                .orElse(new PacienteCacheEntry());

        entry.setPacienteId(evento.getPacienteId());
        entry.setNombres(evento.getNombres());
        entry.setApellidos(evento.getApellidos());
        entry.setDni(evento.getDni());
        entry.setCorreo(evento.getCorreo());
        entry.setTelefono(evento.getTelefono());

        cacheRepo.save(entry);
        log.info("[ASYNC] Caché actualizada para paciente id={}", evento.getPacienteId());
    }
}
