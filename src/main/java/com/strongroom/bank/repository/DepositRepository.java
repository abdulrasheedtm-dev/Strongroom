package com.strongroom.bank.repository;

import com.strongroom.bank.entity.DepositEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepositRepository extends JpaRepository<DepositEntity, Long> {
    Optional<DepositEntity> findByIdempotencyKey(String idempotencyKey);
}
