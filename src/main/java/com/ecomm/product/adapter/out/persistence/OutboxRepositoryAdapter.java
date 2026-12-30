package com.ecomm.product.adapter.out.persistence;

import com.ecomm.product.domain.entity.Outbox;
import com.ecomm.product.domain.enums.OutboxStatus;
import com.ecomm.product.infra.persistence.mapper.OutboxMapper;
import com.ecomm.product.infra.persistence.repository.JpaOutboxRepository;
import com.ecomm.product.port.out.OutboxRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRepositoryAdapter implements OutboxRepositoryPort {

    private final JpaOutboxRepository jpaOutboxRepository;
    private final OutboxMapper outboxMapper;

    @Override
    @Transactional
    public Outbox save(Outbox outbox) {
        try {
            return outboxMapper.toDomain(jpaOutboxRepository.saveAndFlush(outboxMapper.toJpa(outbox)));
        } catch (DataAccessException exception) {
            log.error("Falha ao persistir evento na outbox. outboxId={}", outbox.getId(), exception);
            throw exception;
        }
    }

    @Override
    public List<Outbox> findPending() {
        return jpaOutboxRepository.findTop100ByStatusOrderById(OutboxStatus.PENDING).stream()
                .map(outboxMapper::toDomain)
                .toList();
    }
}