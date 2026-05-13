package com.piedraazul.pacientes.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.citas}")
    private String exchange;

    @Value("${rabbitmq.queue.paciente-registrado}")
    private String queuePacienteRegistrado;

    @Value("${rabbitmq.routingkey.paciente-registrado}")
    private String rkPacienteRegistrado;

    @Value("${rabbitmq.queue.cita-agendada}")
    private String queueCitaAgendada;

    @Value("${rabbitmq.routingkey.cita-agendada}")
    private String rkCitaAgendada;

    @Bean
    public TopicExchange citasExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue queuePacienteRegistrado() {
        return QueueBuilder.durable(queuePacienteRegistrado).build();
    }

    @Bean
    public Queue queueCitaAgendada() {
        return QueueBuilder.durable(queueCitaAgendada).build();
    }

    @Bean
    public Binding bindingPacienteRegistrado() {
        return BindingBuilder.bind(queuePacienteRegistrado())
                .to(citasExchange())
                .with(rkPacienteRegistrado);
    }

    @Bean
    public Binding bindingCitaAgendada() {
        return BindingBuilder.bind(queueCitaAgendada())
                .to(citasExchange())
                .with(rkCitaAgendada);
    }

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
