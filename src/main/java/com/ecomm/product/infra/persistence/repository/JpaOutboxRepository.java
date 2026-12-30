package com.ecomm.product.infra.persistence.repository;

import com.ecomm.product.domain.enums.OutboxStatus;
import com.ecomm.product.infra.persistence.entity.OutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaOutboxRepository extends JpaRepository<OutboxEntity, Long> {

    List<OutboxEntity> findTop100ByStatusOrderById(OutboxStatus status);
}