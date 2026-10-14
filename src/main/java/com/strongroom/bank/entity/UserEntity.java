package com.strongroom.bank.entity;
import jakarta.persistence.*;

import java.util.Locale;

@Entity
@Table(name = "users")
public class UserEntity {
    public enum Role {
        CUSTOMER, ADMIN
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.CUSTOMER;
    @Column(nullable = false)
    private boolean enabled = false;
    public UserEntity() {
    }
    public UserEntity(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;

    }
    @PrePersist
    @PreUpdate
    public void normalizeEmail()
    {
        if(this.email!=null)
        {
            this.email=this.email.trim().toLowerCase(Locale.ROOT);
        }
    }
    public Long getId() {
        return id;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = (email!=null)?email.trim().toLowerCase():null;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    public Role getRole() {
        return role;
    }
    public void setRole(Role role) {
        this.role = role;
    }
    public boolean isEnabled() {
        return enabled;
    }
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
