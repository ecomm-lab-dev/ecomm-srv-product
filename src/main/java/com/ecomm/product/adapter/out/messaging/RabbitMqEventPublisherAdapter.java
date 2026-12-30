package com.ecomm.product.adapter.out.messaging;

import com.ecomm.product.domain.exception.EventPublishException;
import com.ecomm.product.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RabbitMqEventPublisherAdapter implements EventPublisherPort {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.outbox.queue}")
    private String queue;

    @Override
    public void publish(String payload) {
        try {
            rabbitTemplate.convertAndSend("", queue, payload);
        } catch (Exception exception) {
            throw new EventPublishException("Falha ao publicar evento na fila " + queue, exception);
        }
    }
}