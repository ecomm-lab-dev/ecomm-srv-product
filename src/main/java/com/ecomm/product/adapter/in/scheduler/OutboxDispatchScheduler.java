package com.ecomm.product.adapter.in.scheduler;

import com.ecomm.product.domain.entity.Outbox;
import com.ecomm.product.port.out.EventPublisherPort;
import com.ecomm.product.port.out.OutboxRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxDispatchScheduler {

    private final OutboxRepositoryPort outboxRepository;
    private final EventPublisherPort eventPublisher;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.outbox.max-attempts}")
    private int maxAttempts;

    @Scheduled(cron = "${app.outbox.cron}")
    public void dispatch() {
        var pending = outboxRepository.findPending();
        log.info("Cron da outbox executado. pendentes={}", pending.size());
        pending.forEach(outbox -> transactionTemplate.executeWithoutResult(status -> publish(outbox)));
    }

    private void publish(Outbox outbox) {
        try {
            eventPublisher.publish(outbox.getPayload());
            outbox.markAsPublished();
            log.info("Evento da outbox publicado. outboxId={}", outbox.getId());
        } catch (RuntimeException exception) {
            outbox.markAsFailed(errorMessageOf(exception), maxAttempts);
            log.warn("Falha ao publicar evento da outbox. outboxId={}, tentativas={}",
                    outbox.getId(), outbox.getAttempts(), exception);
        }
        outboxRepository.save(outbox);
    }

    private String errorMessageOf(RuntimeException exception) {
        Throwable cause = exception.getCause() != null ? exception.getCause() : exception;
        String message = String.valueOf(cause.getMessage());
        return message.substring(0, Math.min(message.length(), 500));
    }
}