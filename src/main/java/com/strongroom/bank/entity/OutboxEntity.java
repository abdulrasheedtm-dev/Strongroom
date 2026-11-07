package com.strongroom.bank.entity;

import com.strongroom.bank.dto.FinancialTransactionEvent;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "outbox")
public class OutboxEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "transaction_id", nullable = false, updatable = false)
    private Long transactionId;
    @Column(nullable = false, updatable = false)
    @Enumerated(value = EnumType.STRING)
    private FinancialTransactionEvent.EventType eventType;
    @Column(nullable = false, updatable = false)
    private String payload;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;

    public OutboxEntity(Long transactionId, FinancialTransactionEvent.EventType eventType, String payload, LocalDateTime publishedAt) {
        this.transactionId = transactionId;
        this.eventType = eventType;
        this.payload = payload;
        this.publishedAt = publishedAt;
    }

    public OutboxEntity() {
    }

    public Long getId() {
        return id;
    }

    public Long getTransactionId() {
        return transactionId;
    }


    public FinancialTransactionEvent.EventType getEventType() {
        return eventType;
    }


    public String getPayload() {
        return payload;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public enum EventType {
        TRANSFER_COMPLETED, DEPOSIT_COMPLETED
    }
}
