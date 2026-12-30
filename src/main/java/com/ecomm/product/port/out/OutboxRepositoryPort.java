package com.ecomm.product.port.out;

import com.ecomm.product.domain.entity.Outbox;

import java.util.List;

public interface OutboxRepositoryPort {
    Outbox save(Outbox outbox);

    List<Outbox> findPending();
}
