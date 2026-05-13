package com.piedraazul.pacientes.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * ============================================================
 *   PUBLISHER ASÍNCRONO — pacientes-service → RabbitMQ
 * ============================================================
 *
 * Cuando se registra un nuevo paciente, publica un evento
 * para que citas-service actualice su caché local.
 */
@Component
public class PacientePublisher {

    private static final Logger log = LoggerFactory.getLogger(PacientePublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.citas}")
    private String exchange;

    @Value("${rabbitmq.routingkey.paciente-registrado}")
    private String rkPacienteRegistrado;

    public PacientePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicarPacienteRegistrado(PacienteEventoDTO evento) {
        evento.setTipoEvento("PACIENTE_REGISTRADO");
        evento.setTimestamp(LocalDateTime.now());
        rabbitTemplate.convertAndSend(exchange, rkPacienteRegistrado, evento);
        log.info("[ASYNC] Evento publicado → {} | pacienteId={}",
                evento.getTipoEvento(), evento.getPacienteId());
    }
}
