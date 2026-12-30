package com.ecomm.product.domain.entity;

import com.ecomm.product.domain.enums.OutboxStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Outbox {

    private long id;
    private String payload;
    private OutboxStatus status;
    private int attempts;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    private String errorMessage;

    public static Outbox create(String payload) {
        return Outbox.builder()
                .payload(payload)
                .status(OutboxStatus.PENDING)
                .attempts(0)
                .createdAt(LocalDateTime.now())
                .publishedAt(null)
                .errorMessage(null)
                .build();
    }

    public static Outbox reconstruct(long id,
                                     String payload,
                                     OutboxStatus status,
                                     int attempts,
                                     LocalDateTime createdAt,
                                     LocalDateTime publishedAt,
                                     String errorMessage) {
        return Outbox.builder()
                .id(id)
                .payload(payload)
                .status(status)
                .attempts(attempts)
                .createdAt(createdAt)
                .publishedAt(publishedAt)
                .errorMessage(errorMessage)
                .build();
    }

    public void markAsPublished() {
        this.status = OutboxStatus.PUBLISHED;
        this.publishedAt = LocalDateTime.now();
    }

    public void markAsFailed(String errorMessage, int maxAttempts) {
        this.errorMessage = errorMessage;
        this.attempts = this.attempts + 1;
        if (this.attempts >= maxAttempts) {
            this.status = OutboxStatus.FAILED;
        }
    }
}
