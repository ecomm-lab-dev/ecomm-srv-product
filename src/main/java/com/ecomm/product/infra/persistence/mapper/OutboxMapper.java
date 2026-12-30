package com.ecomm.product.infra.persistence.mapper;

import com.ecomm.product.domain.entity.Outbox;
import com.ecomm.product.infra.persistence.entity.OutboxEntity;
import org.springframework.stereotype.Component;

@Component
public class OutboxMapper {

    public OutboxEntity toJpa(Outbox outbox) {
        return OutboxEntity.builder()
                .id(outbox.getId() == 0 ? null : outbox.getId())
                .payload(outbox.getPayload())
                .status(outbox.getStatus())
                .attempts(outbox.getAttempts())
                .createdAt(outbox.getCreatedAt())
                .publishedAt(outbox.getPublishedAt())
                .errorMessage(outbox.getErrorMessage())
                .build();
    }

    public Outbox toDomain(OutboxEntity entity) {
        return Outbox.reconstruct(
                entity.getId(),
                entity.getPayload(),
                entity.getStatus(),
                entity.getAttempts(),
                entity.getCreatedAt(),
                entity.getPublishedAt(),
                entity.getErrorMessage()
        );
    }
}
