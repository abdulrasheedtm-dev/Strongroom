package com.strongroom.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bootstrap")
public class BootstrapEntity {
    @Id
    private Long id;
    @Column(nullable = false)
    private boolean bootstrapAvailable = true;
    public BootstrapEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isBootstrapAvailable() {
        return bootstrapAvailable;
    }

    public void setBootstrapAvailable(boolean bootstrapAvailable) {
        this.bootstrapAvailable = bootstrapAvailable;
    }

    public BootstrapEntity(Long id, boolean bootstrapAvailable) {
        this.id = id;
        this.bootstrapAvailable = bootstrapAvailable;
    }
}
