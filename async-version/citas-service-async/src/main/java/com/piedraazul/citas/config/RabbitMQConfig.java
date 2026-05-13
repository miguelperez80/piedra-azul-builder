package com.piedraazul.citas.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ============================================================
 *   CONFIGURACIÓN DE MENSAJERÍA ASÍNCRONA — RabbitMQ
 * ============================================================
 *
 * Arquitectura de mensajes:
 *
 *  citas-service           RabbitMQ              pacientes-service
 *       │                                                │
 *       │──► cita.agendada ──► [citas.exchange] ────────►│
 *       │                                                │
 *       │◄── paciente.registrado ◄─ [citas.exchange] ◄──│
 *       │
 *       │──► cita.cancelada ──► [citas.exchange]
 *
 * Se usa un TopicExchange para poder enrutar por patrón (#, *).
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.citas}")
    private String exchange;

    @Value("${rabbitmq.queue.cita-agendada}")
    private String queueCitaAgendada;

    @Value("${rabbitmq.queue.cita-cancelada}")
    private String queueCitaCancelada;

    @Value("${rabbitmq.queue.paciente-registrado}")
    private String queuePacienteRegistrado;

    @Value("${rabbitmq.routingkey.cita-agendada}")
    private String rkCitaAgendada;

    @Value("${rabbitmq.routingkey.cita-cancelada}")
    private String rkCitaCancelada;

    @Value("${rabbitmq.routingkey.paciente-registrado}")
    private String rkPacienteRegistrado;

    // ── Exchange ──────────────────────────────────────────────────────────────

    @Bean
    public TopicExchange citasExchange() {
        return new TopicExchange(exchange);
    }

    // ── Queues ────────────────────────────────────────────────────────────────

    @Bean
    public Queue queueCitaAgendada() {
        return QueueBuilder.durable(queueCitaAgendada).build();
    }

    @Bean
    public Queue queueCitaCancelada() {
        return QueueBuilder.durable(queueCitaCancelada).build();
    }

    @Bean
    public Queue queuePacienteRegistrado() {
        return QueueBuilder.durable(queuePacienteRegistrado).build();
    }

    // ── Bindings (Queue ↔ Exchange + RoutingKey) ──────────────────────────────

    @Bean
    public Binding bindingCitaAgendada() {
        return BindingBuilder.bind(queueCitaAgendada())
                .to(citasExchange())
                .with(rkCitaAgendada);
    }

    @Bean
    public Binding bindingCitaCancelada() {
        return BindingBuilder.bind(queueCitaCancelada())
                .to(citasExchange())
                .with(rkCitaCancelada);
    }

    @Bean
    public Binding bindingPacienteRegistrado() {
        return BindingBuilder.bind(queuePacienteRegistrado())
                .to(citasExchange())
                .with(rkPacienteRegistrado);
    }

    // ── Serialización JSON ────────────────────────────────────────────────────

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory factory) {
        RabbitTemplate template = new RabbitTemplate(factory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
