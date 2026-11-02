package com.strongroom.bank.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "refreshtoken", indexes = @Index(name = "idx_refresh_token_family", columnList = "family_id"))
public class RefreshTokenEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne()
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    @Column(unique = true, nullable = false)
    private String tokenHash;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "family_id", nullable = false)
    private RefreshTokenFamilyEntity family;
    @CreationTimestamp()
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime revokedAt;

    public RefreshTokenEntity() {
    }

    public RefreshTokenEntity(Long id, UserEntity user, String tokenHash, RefreshTokenFamilyEntity family, LocalDateTime createdAt, LocalDateTime expiresAt, LocalDateTime revokedAt) {
        this.id = id;
        this.user = user;
        this.tokenHash = tokenHash;
        this.family = family;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public RefreshTokenFamilyEntity getFamily() {
        return family;
    }

    public void setFamily(RefreshTokenFamilyEntity family) {
        this.family = family;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }
}
