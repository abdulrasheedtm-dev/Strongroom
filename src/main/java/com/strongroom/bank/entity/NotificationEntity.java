package com.strongroom.bank.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", uniqueConstraints = {@UniqueConstraint(name = "uk_transfer_type", columnNames = {"user_id", "transfer_id", "type"})}, indexes = {@Index(name = "idx_notification_user_created", columnList = "user_id,created_at")})
public class NotificationEntity {
    public enum Type {
        TRANSFER_SENT, TRANSFER_RECEIVED, DEPOSIT_COMPLETED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    @Column(name = "transfer_id", nullable = false, updatable = false)
    private Long transferId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Type type;
    @Column(nullable = false, length = 500)
    private String message;
    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public NotificationEntity() {
    }

    public NotificationEntity(UserEntity user, Long transferId, Type type, String message, boolean isRead) {
        this.user = user;
        this.transferId = transferId;
        this.type = type;
        this.message = message;
        this.isRead = isRead;
    }

    public Long getId() {
        return id;
    }


    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public Long getTransferId() {
        return transferId;
    }

    public void setTransferId(Long transferId) {
        this.transferId = transferId;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}
