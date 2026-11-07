package com.strongroom.bank.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ledger", check = @CheckConstraint(name = "chk_ledger_transaction_parent", constraint = "(transfer_id IS NOT NULL AND deposit_id IS NULL)OR(transfer_id IS NULL AND deposit_id IS NOT NULL)"))
public class LedgerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false, updatable = false)
    private AccountEntity account;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_id", updatable = false)
    private TransferEntity transfer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deposit_id", updatable = false)
    private DepositEntity deposit;
    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private EntryType entryType;
    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public LedgerEntity() {
    }

    public LedgerEntity(AccountEntity account, TransferEntity transfer, DepositEntity deposit, EntryType entryType, BigDecimal amount) {
        this.account = account;
        this.transfer = transfer;
        this.deposit = deposit;
        this.entryType = entryType;
        this.amount = amount;
    }

    public AccountEntity getAccount() {
        return account;
    }

    public TransferEntity getTransfer() {
        return transfer;
    }

    public DepositEntity getDeposit() {
        return deposit;
    }


    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public EntryType getEntryType() {
        return entryType;
    }


    public BigDecimal getAmount() {
        return amount;
    }


    public enum EntryType {
        DEBIT, CREDIT
    }
}
