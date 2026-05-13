package com.piedraazul.citas.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * ============================================================
 *   PUBLISHER ASÍNCRONO — citas-service → RabbitMQ
 * ============================================================
 *
 * Publica eventos de dominio en el exchange de RabbitMQ.
 * La publicación es "fire-and-forget": citas-service NO espera
 * ninguna respuesta de pacientes-service.
 *
 * Flujo asíncrono completo:
 *
 *  [POST /api/citas]
 *       │
 *       ▼
 *  CitaServiceAsync.agendarCita()
 *       │── guarda Cita en BD local
 *       │── publica CitaEventoDTO en exchange (NO bloquea)
 *       └── devuelve respuesta inmediata al cliente
 *
 *  Mientras tanto, en paralelo:
 *  RabbitMQ ──► pacientes-service (CitaListener)
 *                   └── procesa el evento, envía email, actualiza stats, etc.
 */
@Component
public class CitaPublisher {

    private static final Logger log = LoggerFactory.getLogger(CitaPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.citas}")
    private String exchange;

    @Value("${rabbitmq.routingkey.cita-agendada}")
    private String rkCitaAgendada;

    @Value("${rabbitmq.routingkey.cita-cancelada}")
    private String rkCitaCancelada;

    public CitaPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publica evento cuando se agenda una cita.
     * La llamada es no-bloqueante: el método retorna inmediatamente.
     */
    public void publicarCitaAgendada(CitaEventoDTO evento) {
        evento.setTipoEvento("CITA_AGENDADA");
        rabbitTemplate.convertAndSend(exchange, rkCitaAgendada, evento);
        log.info("[ASYNC] Evento publicado → {} | citaId={} | pacienteId={}",
                evento.getTipoEvento(), evento.getCitaId(), evento.getPacienteId());
    }

    /**
     * Publica evento cuando se cancela una cita.
     */
    public void publicarCitaCancelada(CitaEventoDTO evento) {
        evento.setTipoEvento("CITA_CANCELADA");
        rabbitTemplate.convertAndSend(exchange, rkCitaCancelada, evento);
        log.info("[ASYNC] Evento publicado → {} | citaId={}",
                evento.getTipoEvento(), evento.getCitaId());
    }
}
