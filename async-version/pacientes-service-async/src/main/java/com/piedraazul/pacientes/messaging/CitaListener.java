package com.piedraazul.pacientes.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * ============================================================
 *   CONSUMER ASÍNCRONO — pacientes-service escucha citas
 * ============================================================
 *
 * Reacciona a eventos publicados por citas-service.
 * Ejemplo de uso: enviar correo de confirmación, registrar
 * estadísticas, notificar al médico, etc.
 *
 * IMPORTANTE: este método se ejecuta en un hilo separado
 * del del request original. El paciente ya recibió su respuesta
 * HTTP mucho antes de que esto se procese.
 */
@Component
public class CitaListener {

    private static final Logger log = LoggerFactory.getLogger(CitaListener.class);

    @RabbitListener(queues = "${rabbitmq.queue.cita-agendada}")
    public void onCitaAgendada(CitaEventoDTO evento) {
        log.info("[ASYNC] Cita agendada recibida → citaId={} | paciente={} | fecha={}",
                evento.getCitaId(), evento.getPacienteNombre(), evento.getFechaHora());

        // Aquí puedes agregar lógica real:
        // - enviarCorreoConfirmacion(evento.getPacienteCorreo(), evento)
        // - notificarMedico(evento)
        // - actualizarEstadisticasPaciente(evento.getPacienteId())
        enviarCorreoSimulado(evento);
    }

    private void enviarCorreoSimulado(CitaEventoDTO evento) {
        log.info("[ASYNC][SIMULADO] Enviando correo a {} para cita el {}",
                evento.getPacienteCorreo(), evento.getFechaHora());
        // En producción: integrar con servicio de email (SendGrid, SES, etc.)
    }
}
