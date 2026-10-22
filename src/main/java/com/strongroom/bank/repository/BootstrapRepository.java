package com.strongroom.bank.repository;

import com.strongroom.bank.entity.BootstrapEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface BootstrapRepository extends JpaRepository<BootstrapEntity, Long> {
    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BootstrapEntity> findById(Long id);
}
