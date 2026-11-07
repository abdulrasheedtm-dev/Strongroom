package com.strongroom.bank.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "deposits", uniqueConstraints = @UniqueConstraint(name = "uk_deposit_idempotency_key", columnNames = "idempotency_key"))
public class DepositEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity account;
    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(name = "idempotency_key", nullable = false, updatable = false)
    private String idempotencyKey;
    @Column(nullable = false, updatable = false, length = 100)
    private String fundingReference;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public DepositEntity() {
    }

    public DepositEntity(AccountEntity account, BigDecimal amount, String idempotencyKey, String fundingReference) {
        this.account = account;
        this.amount = amount;
        this.idempotencyKey = idempotencyKey;
        this.fundingReference = fundingReference;
    }

    public AccountEntity getAccount() {
        return account;
    }


    public BigDecimal getAmount() {
        return amount;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getFundingReference() {
        return fundingReference;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
